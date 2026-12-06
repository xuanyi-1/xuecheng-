package com.xuecheng.content.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xuecheng.content.dto.CourseTeacherSaveRequest;
import com.xuecheng.content.dto.TeachplanSaveRequest;
import com.xuecheng.content.entity.CourseBase;
import com.xuecheng.content.entity.CourseTeacher;
import com.xuecheng.content.entity.Teachplan;
import com.xuecheng.content.mapper.CourseBaseMapper;
import com.xuecheng.content.mapper.CourseTeacherMapper;
import com.xuecheng.content.mapper.TeachplanMapper;
import com.xuecheng.content.service.CourseStructureService;
import com.xuecheng.content.vo.CourseTeacherVO;
import com.xuecheng.content.vo.TeachplanNodeVO;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Profile("local")
public class CourseStructureServiceImpl implements CourseStructureService {

    private static final int ACTIVE = 1;
    private static final int INACTIVE = 0;
    private static final long ROOT = 0L;
    private static final int CHAPTER = 1;
    private static final int SECTION = 2;

    private final CourseBaseMapper courses;
    private final TeachplanMapper plans;
    private final CourseTeacherMapper courseTeachers;

    public CourseStructureServiceImpl(CourseBaseMapper courses, TeachplanMapper plans, CourseTeacherMapper courseTeachers) {
        this.courses = courses;
        this.plans = plans;
        this.courseTeachers = courseTeachers;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeachplanNodeVO> outline(long companyId, long courseId) {
        requireCourse(companyId, courseId, false);
        Map<Long, List<Teachplan>> byParent = plans.selectList(activePlans(courseId)
                        .orderByAsc(Teachplan::getOrderby, Teachplan::getId)).stream()
                .collect(Collectors.groupingBy(Teachplan::getParentid));

        return byParent.getOrDefault(ROOT, Collections.emptyList()).stream()
                .filter(chapter -> chapter.getGrade() == CHAPTER)
                .map(chapter -> new TeachplanNodeVO(chapter,
                        byParent.getOrDefault(chapter.getId(), Collections.emptyList()).stream()
                                .filter(section -> section.getGrade() == SECTION)
                                .map(section -> new TeachplanNodeVO(section, Collections.emptyList()))
                                .collect(Collectors.toList())))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public TeachplanNodeVO savePlan(long companyId, TeachplanSaveRequest request) {
        requireCourse(companyId, request.getCourseId(), true);
        validateParent(request);
        if (request.getStartTime() != null && request.getEndTime() != null
                && !request.getEndTime().isAfter(request.getStartTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "结束时间必须晚于开始时间");
        }
        LocalDateTime now = LocalDateTime.now();
        String preview = request.getGrade() == SECTION && "1".equals(request.getIsPreview()) ? "1" : "0";
        if (request.getId() == null) {
            List<Teachplan> siblings = siblings(request.getCourseId(), request.getParentid());
            Teachplan plan = new Teachplan();
            plan.setCourseId(request.getCourseId());
            plan.setParentid(request.getParentid());
            plan.setGrade(request.getGrade());
            plan.setPname(request.getPname().trim());
            plan.setOrderby(nextOrder(siblings));
            plan.setStatus(ACTIVE);
            plan.setIsPreview(preview);
            plan.setStartTime(request.getStartTime());
            plan.setEndTime(request.getEndTime());
            plan.setCreateDate(now);
            plans.insert(plan);
            return new TeachplanNodeVO(plan, Collections.emptyList());
        }

        Teachplan old = requireActivePlan(request.getId(), request.getCourseId());
        if (!old.getParentid().equals(request.getParentid()) || !old.getGrade().equals(request.getGrade())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "编辑节点时不能修改所属章节或层级");
        }
        plans.update(null, Wrappers.<Teachplan>lambdaUpdate()
                .eq(Teachplan::getId, old.getId())
                .eq(Teachplan::getCourseId, old.getCourseId())
                .set(Teachplan::getPname, request.getPname().trim())
                .set(Teachplan::getIsPreview, preview)
                .set(Teachplan::getStartTime, request.getStartTime())
                .set(Teachplan::getEndTime, request.getEndTime())
                .set(Teachplan::getChangeDate, now));
        return new TeachplanNodeVO(requireActivePlan(old.getId(), old.getCourseId()), Collections.emptyList());
    }

    private void validateParent(TeachplanSaveRequest request) {
        if (request.getGrade() == CHAPTER && request.getParentid() == ROOT) {
            return;
        }
        if (request.getGrade() == SECTION && request.getParentid() != ROOT) {
            Teachplan parent = plans.selectOne(activePlans(request.getCourseId())
                    .eq(Teachplan::getId, request.getParentid())
                    .eq(Teachplan::getGrade, CHAPTER)
                    .eq(Teachplan::getParentid, ROOT));
            if (parent != null) {
                return;
            }
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "小节必须属于本课程的有效章节");
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void deletePlan(long companyId, long id) {
        Teachplan plan = lockCourseOfPlan(companyId, id);
        if (plans.selectCount(activePlans(plan.getCourseId()).eq(Teachplan::getParentid, id)) > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "请先删除该章下的小节");
        }
        plans.update(null, Wrappers.<Teachplan>lambdaUpdate()
                .eq(Teachplan::getId, id)
                .eq(Teachplan::getCourseId, plan.getCourseId())
                .set(Teachplan::getStatus, INACTIVE)
                .set(Teachplan::getChangeDate, LocalDateTime.now()));
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void movePlan(long companyId, long id, int offset) {
        Teachplan plan = lockCourseOfPlan(companyId, id);
        List<Teachplan> siblings = siblings(plan.getCourseId(), plan.getParentid());
        for (int index = 0; index < siblings.size(); index++) {
            if (siblings.get(index).getId() != id) {
                continue;
            }
            int target = index + offset;
            if (target >= 0 && target < siblings.size()) {
                Collections.swap(siblings, index, target);
                writeOrder(siblings);
            }
            return;
        }
    }

    private int nextOrder(List<Teachplan> siblings) {
        if (siblings.isEmpty()) {
            return 1;
        }
        Integer last = siblings.get(siblings.size() - 1).getOrderby();
        if (last == null || last == Integer.MAX_VALUE) {
            writeOrder(siblings);
            return siblings.size() + 1;
        }
        return Math.max(0, last) + 1;
    }

    private void writeOrder(List<Teachplan> siblings) {
        LocalDateTime now = LocalDateTime.now();
        for (int index = 0; index < siblings.size(); index++) {
            Teachplan item = siblings.get(index);
            int order = index + 1;
            if (!Objects.equals(item.getOrderby(), order)) {
                plans.update(null, Wrappers.<Teachplan>lambdaUpdate()
                        .eq(Teachplan::getId, item.getId())
                        .eq(Teachplan::getCourseId, item.getCourseId())
                        .set(Teachplan::getOrderby, order)
                        .set(Teachplan::getChangeDate, now));
            }
        }
    }

    private List<Teachplan> siblings(long courseId, long parentId) {
        return plans.selectList(activePlans(courseId)
                .eq(Teachplan::getParentid, parentId)
                .orderByAsc(Teachplan::getOrderby, Teachplan::getId));
    }

    private LambdaQueryWrapper<Teachplan> activePlans(long courseId) {
        return Wrappers.<Teachplan>lambdaQuery()
                .eq(Teachplan::getCourseId, courseId)
                .eq(Teachplan::getStatus, ACTIVE);
    }

    private Teachplan lockCourseOfPlan(long companyId, long id) {
        Teachplan plan = plans.selectById(id);
        if (plan == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "大纲节点不存在");
        }
        requireCourse(companyId, plan.getCourseId(), true);
        return requireActivePlan(id, plan.getCourseId());
    }

    private Teachplan requireActivePlan(long id, long courseId) {
        Teachplan plan = plans.selectOne(activePlans(courseId).eq(Teachplan::getId, id));
        if (plan == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "大纲节点不存在");
        }
        return plan;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseTeacherVO> teachers(long companyId, long courseId) {
        requireCourse(companyId, courseId, false);
        return courseTeachers.selectList(Wrappers.<CourseTeacher>lambdaQuery()
                        .eq(CourseTeacher::getCourseId, courseId)
                        .orderByAsc(CourseTeacher::getId)).stream()
                .map(CourseTeacherVO::new)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public CourseTeacherVO saveTeacher(long companyId, CourseTeacherSaveRequest request) {
        requireCourse(companyId, request.getCourseId(), true);
        try {
            if (request.getCourseTeacherId() == null) {
                CourseTeacher teacher = new CourseTeacher();
                teacher.setCourseId(request.getCourseId());
                teacher.setTeacherName(request.getTeacherName().trim());
                teacher.setPosition(request.getPosition().trim());
                teacher.setIntroduction(request.getIntroduction());
                teacher.setPhotograph(request.getPhotograph());
                teacher.setCreateDate(LocalDateTime.now());
                courseTeachers.insert(teacher);
                return new CourseTeacherVO(teacher);
            }
            long id = request.getCourseTeacherId();
            requireTeacher(request.getCourseId(), id);
            courseTeachers.update(null, Wrappers.<CourseTeacher>lambdaUpdate()
                    .eq(CourseTeacher::getId, id)
                    .eq(CourseTeacher::getCourseId, request.getCourseId())
                    .set(CourseTeacher::getTeacherName, request.getTeacherName().trim())
                    .set(CourseTeacher::getPosition, request.getPosition().trim())
                    .set(CourseTeacher::getIntroduction, request.getIntroduction())
                    .set(CourseTeacher::getPhotograph, request.getPhotograph()));
            return new CourseTeacherVO(requireTeacher(request.getCourseId(), id));
        } catch (DuplicateKeyException error) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "这门课程已有同名教师", error);
        }
    }

    @Override
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void deleteTeacher(long companyId, long courseId, long teacherId) {
        requireCourse(companyId, courseId, true);
        if (courseTeachers.delete(teacherQuery(courseId, teacherId)) != 1) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "课程教师不存在");
        }
    }

    private CourseTeacher requireTeacher(long courseId, long teacherId) {
        CourseTeacher teacher = courseTeachers.selectOne(teacherQuery(courseId, teacherId));
        if (teacher == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "课程教师不存在");
        }
        return teacher;
    }

    private LambdaQueryWrapper<CourseTeacher> teacherQuery(long courseId, long teacherId) {
        return Wrappers.<CourseTeacher>lambdaQuery()
                .eq(CourseTeacher::getId, teacherId)
                .eq(CourseTeacher::getCourseId, courseId);
    }

    private void requireCourse(long companyId, long courseId, boolean writing) {
        LambdaQueryWrapper<CourseBase> query = Wrappers.<CourseBase>lambdaQuery()
                .eq(CourseBase::getId, courseId)
                .eq(CourseBase::getCompanyId, companyId);
        if (writing) {
            query.last("FOR UPDATE");
        }

        CourseBase course = courses.selectOne(query);
        if (course == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "课程不存在");
        }
        if (writing && (!"203001".equals(course.getStatus())
                || !("202001".equals(course.getAuditStatus()) || "202002".equals(course.getAuditStatus())))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "当前课程状态不允许编辑");
        }
    }
}
