package com.xuecheng.content.service;

import com.xuecheng.content.dto.CoursePageParams;
import com.xuecheng.content.dto.CourseQueryRequest;
import com.xuecheng.content.vo.CoursePageVO;

public interface CourseQueryService {

    CoursePageVO list(CoursePageParams pageParams, CourseQueryRequest request);
}