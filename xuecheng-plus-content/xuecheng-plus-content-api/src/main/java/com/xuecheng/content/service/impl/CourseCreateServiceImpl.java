package com.xuecheng.content.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.xuecheng.content.dto.CourseCreateRequest;
import com.xuecheng.content.dto.CourseEditRequest;
import com.xuecheng.content.entity.CourseBase;
import com.xuecheng.content.entity.CourseCategory;
import com.xuecheng.content.entity.CourseMarket;
import com.xuecheng.content.mapper.CourseBaseMapper;
import com.xuecheng.content.mapper.CourseCategoryMapper;
import com.xuecheng.content.mapper.CourseMarketMapper;
import com.xuecheng.content.service.CourseCreateService;
import com.xuecheng.content.vo.CourseCategoryVO;
import com.xuecheng.content.vo.CourseCreatedVO;
import com.xuecheng.content.vo.CourseDetailVO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ResponseStatusException;

@Service
@Profile("local")
public class CourseCreateServiceImpl implements CourseCreateService {

    private static final String ROOT_CATEGORY_ID = "1";
    private static final String PAID = "201001";
    private static final String AUDIT_NOT_SUBMITTED = "202002";
    private static final String UNPUBLISHED = "203001";

    private final CourseBaseMapper courses;
    private final CourseCategoryMapper categories;
    private final CourseMarketMapper markets;

    public CourseCreateServiceImpl(CourseBaseMapper courses,
                                   CourseCategoryMapper categories,
                                   CourseMarketMapper markets) {
        this.courses = courses;
        this.categories = categories;
        this.markets = markets;
    }

    @Override
    public List<CourseCategoryVO> categoryTree() {
        List<CourseCategory> visible = categories.selectList(Wrappers.<CourseCategory>lambdaQuery()
                .eq(CourseCategory::getIsShow, 1)
                .orderByAsc(CourseCategory::getOrderby, CourseCategory::getId));
        Map<String, List<CourseCategory>> byParent = visible.stream()
                .collect(Collectors.groupingBy(CourseCategory::getParentid));

        List<CourseCategoryVO> tree = new ArrayList<>();
        for (CourseCategory parent : byParent.getOrDefault(ROOT_CATEGORY_ID, Collections.emptyList())) {
            List<CourseCategoryVO> children = byParent.getOrDefault(parent.getId(), Collections.emptyList())
                    .stream()
                    .filter(child -> Integer.valueOf(1).equals(child.getIsLeaf()))
                    // The admin cascader identifies a leaf by the absence of a child array.
                    .map(child -> categoryNode(child, null))
                    .collect(Collectors.toList());
            if (!children.isEmpty()) {
                tree.add(categoryNode(parent, children));
            }
        }
        return tree;
    }

    private CourseCategoryVO categoryNode(CourseCategory category, List<CourseCategoryVO> children) {
        String label = StringUtils.hasText(category.getLabel()) ? category.getLabel() : category.getName();
        return new CourseCategoryVO(category.getId(), label, children);
    }

    @Override
    @Transactional
    public CourseCreatedVO create(long companyId, CourseCreateRequest request) {
        CourseCategory child = requireCategory(request);
        boolean paid = validatePrice(request);
        CourseBase course = new CourseBase();
        course.setCompanyId(companyId);
        course.setName(request.getName().trim());
        course.setUsers(request.getUsers().trim());
        course.setTags(request.getTags());
        course.setMt(child.getParentid());
        course.setSt(child.getId());
        course.setGrade(request.getGrade());
        course.setTeachmode(request.getTeachmode());
        course.setDescription(request.getDescription());
        course.setPic(request.getPic());
        course.setAuditStatus(AUDIT_NOT_SUBMITTED);
        course.setStatus(UNPUBLISHED);
        course.setCreateDate(LocalDateTime.now());

        if (courses.insert(course) != 1 || course.getId() == null) {
            throw new IllegalStateException("保存课程基本信息失败");
        }

        CourseMarket market = newMarket(course.getId(), request, paid);
        if (markets.insert(market) != 1) {
            throw new IllegalStateException("保存课程营销信息失败");
        }

        return new CourseCreatedVO(course.getId(), course.getName(), course.getAuditStatus(), course.getStatus());
    }

    private CourseMarket newMarket(Long id, CourseCreateRequest request, boolean paid) {
        CourseMarket market = new CourseMarket();
        market.setId(id);
        market.setCharge(request.getCharge());
        market.setPrice(paid ? request.getPrice() : BigDecimal.ZERO);
        market.setOriginalPrice(paid ? request.getOriginalPrice() : null);
        market.setQq(request.getQq());
        market.setWechat(request.getWechat());
        market.setPhone(request.getPhone());
        market.setValidDays(request.getValidDays() == null ? 365 : request.getValidDays());
        return market;
    }

    private CourseCategory requireCategory(CourseCreateRequest request) {
        CourseCategory parent = categories.selectById(request.getMt());
        CourseCategory child = categories.selectById(request.getSt());
        if (parent == null || child == null
                || !ROOT_CATEGORY_ID.equals(parent.getParentid())
                || !parent.getId().equals(child.getParentid())
                || !Integer.valueOf(1).equals(parent.getIsShow())
                || !Integer.valueOf(1).equals(child.getIsShow())
                || !Integer.valueOf(1).equals(child.getIsLeaf())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "请选择有效的课程分类");
        }
        return child;
    }

    private boolean validatePrice(CourseCreateRequest request) {
        boolean paid = PAID.equals(request.getCharge());
        if (paid && (request.getPrice() == null || request.getPrice().signum() <= 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "收费课程的现价必须大于 0");
        }
        return paid;
    }

    @Override
    @Transactional(readOnly = true)
    public CourseDetailVO detail(long companyId, long id) {
        CourseBase course = requireOwnedCourse(companyId, id, false);
        return new CourseDetailVO(course, markets.selectById(id));
    }

    @Override
    @Transactional
    public CourseDetailVO update(long companyId, CourseEditRequest request) {
        long id = request.getId();
        CourseBase current = requireOwnedCourse(companyId, id, true);
        if (!UNPUBLISHED.equals(current.getStatus())
                || !(AUDIT_NOT_SUBMITTED.equals(current.getAuditStatus()) || "202001".equals(current.getAuditStatus()))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "当前课程状态不允许编辑");
        }
        if (!current.getTeachmode().equals(request.getTeachmode())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "课程授课形式创建后不可修改");
        }

        CourseCategory child = requireCategory(request);
        boolean paid = validatePrice(request);
        courses.update(null, Wrappers.<CourseBase>lambdaUpdate()
                .eq(CourseBase::getId, id)
                .eq(CourseBase::getCompanyId, companyId)
                .set(CourseBase::getName, request.getName().trim())
                .set(CourseBase::getUsers, request.getUsers().trim())
                .set(CourseBase::getTags, request.getTags())
                .set(CourseBase::getMt, child.getParentid())
                .set(CourseBase::getSt, child.getId())
                .set(CourseBase::getGrade, request.getGrade())
                .set(CourseBase::getDescription, request.getDescription())
                .set(CourseBase::getPic, request.getPic())
                .set(CourseBase::getChangeDate, LocalDateTime.now()));

        CourseMarket market = newMarket(id, request, paid);
        if (markets.selectById(id) == null) {
            markets.insert(market);
        } else {
            markets.update(null, Wrappers.<CourseMarket>lambdaUpdate()
                    .eq(CourseMarket::getId, id)
                    .set(CourseMarket::getCharge, market.getCharge())
                    .set(CourseMarket::getPrice, market.getPrice())
                    .set(CourseMarket::getOriginalPrice, market.getOriginalPrice())
                    .set(CourseMarket::getQq, market.getQq())
                    .set(CourseMarket::getWechat, market.getWechat())
                    .set(CourseMarket::getPhone, market.getPhone())
                    .set(CourseMarket::getValidDays, market.getValidDays()));
        }
        return new CourseDetailVO(requireOwnedCourse(companyId, id, false), market);
    }

    private CourseBase requireOwnedCourse(long companyId, long id, boolean forUpdate) {
        LambdaQueryWrapper<CourseBase> query = Wrappers.<CourseBase>lambdaQuery()
                .eq(CourseBase::getId, id)
                .eq(CourseBase::getCompanyId, companyId);
        if (forUpdate) {
            query.last("FOR UPDATE");
        }
        CourseBase course = courses.selectOne(query);
        if (course == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "课程不存在");
        }
        return course;
    }
}
