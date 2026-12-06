package com.xuecheng.content.api;

import com.xuecheng.content.dto.CoursePageParams;
import com.xuecheng.content.dto.CourseQueryRequest;
import com.xuecheng.content.service.CourseQueryService;
import com.xuecheng.content.vo.CoursePageVO;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import javax.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirement(name = "organizationJwt")
@Profile("local")
public class CourseQueryController {

    private final CourseQueryService courses;

    public CourseQueryController(CourseQueryService courses) {
        this.courses = courses;
    }

    @PostMapping("/course/list")
    public CoursePageVO list(@AuthenticationPrincipal Jwt jwt,
                             @Valid @ModelAttribute CoursePageParams pageParams,
                             @Valid @RequestBody(required = false) CourseQueryRequest request) {
        return courses.list(Long.parseLong(jwt.getClaimAsString("company_id")), pageParams, request == null ? new CourseQueryRequest() : request);
    }
}