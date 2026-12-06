package com.xuecheng.content.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xuecheng.content.dto.CoursePageParams;
import com.xuecheng.content.dto.CourseQueryRequest;
import com.xuecheng.content.entity.CourseBase;
import com.xuecheng.content.mapper.CourseBaseMapper;
import com.xuecheng.content.service.CourseQueryService;
import com.xuecheng.content.vo.CourseListItemVO;
import com.xuecheng.content.vo.CoursePageVO;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@Profile("local")
public class CourseQueryServiceImpl implements CourseQueryService {

    private final CourseBaseMapper courses;
    private final long companyId;

    public CourseQueryServiceImpl(CourseBaseMapper courses,
                                  @Value("${course.query.company-id}") long companyId) {
        this.courses = courses;
        this.companyId = companyId;
    }

    @Override
    public CoursePageVO list(CoursePageParams pageParams, CourseQueryRequest request) {
        String courseName = StringUtils.trimWhitespace(request.getCourseName());
        String auditStatus = StringUtils.trimWhitespace(request.getAuditStatus());
        String publishStatus = StringUtils.trimWhitespace(request.getPublishStatus());

        IPage<CourseBase> result = courses.selectPage(
                new Page<>(pageParams.getPageNo(), pageParams.getPageSize()),
                Wrappers.<CourseBase>lambdaQuery()
                        .eq(CourseBase::getCompanyId, companyId)
                        .like(StringUtils.hasText(courseName), CourseBase::getName, courseName)
                        .eq(StringUtils.hasText(auditStatus), CourseBase::getAuditStatus, auditStatus)
                        .eq(StringUtils.hasText(publishStatus), CourseBase::getStatus, publishStatus)
                        .orderByDesc(CourseBase::getId));

        List<CourseListItemVO> items = result.getRecords().stream()
                .map(course -> new CourseListItemVO(
                        course.getId(), course.getName(), course.getCreateDate(),
                        course.getAuditStatus(), course.getStatus(), course.getTeachmode()))
                .collect(Collectors.toList());
        return new CoursePageVO(items, result.getTotal(), result.getCurrent(), result.getSize());
    }
}