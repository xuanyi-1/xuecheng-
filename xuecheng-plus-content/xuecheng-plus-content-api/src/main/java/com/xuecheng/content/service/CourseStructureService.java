package com.xuecheng.content.service;

import com.xuecheng.content.dto.CourseTeacherSaveRequest;
import com.xuecheng.content.dto.TeachplanSaveRequest;
import com.xuecheng.content.vo.CourseTeacherVO;
import com.xuecheng.content.vo.TeachplanNodeVO;
import java.util.List;

public interface CourseStructureService {

    List<TeachplanNodeVO> outline(long companyId, long courseId);

    TeachplanNodeVO savePlan(long companyId, TeachplanSaveRequest request);

    void deletePlan(long companyId, long id);

    void movePlan(long companyId, long id, int offset);

    List<CourseTeacherVO> teachers(long companyId, long courseId);

    CourseTeacherVO saveTeacher(long companyId, CourseTeacherSaveRequest request);

    void deleteTeacher(long companyId, long courseId, long teacherId);
}
