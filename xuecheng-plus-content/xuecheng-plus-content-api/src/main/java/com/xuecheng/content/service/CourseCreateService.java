package com.xuecheng.content.service;

import com.xuecheng.content.dto.CourseCreateRequest;
import com.xuecheng.content.dto.CourseEditRequest;
import com.xuecheng.content.vo.CourseCategoryVO;
import com.xuecheng.content.vo.CourseCreatedVO;
import com.xuecheng.content.vo.CourseDetailVO;
import java.util.List;

public interface CourseCreateService {

    List<CourseCategoryVO> categoryTree();

    CourseDetailVO detail(long companyId, long id);

    CourseDetailVO update(long companyId, CourseEditRequest request);

    CourseCreatedVO create(long companyId, CourseCreateRequest request);
}
