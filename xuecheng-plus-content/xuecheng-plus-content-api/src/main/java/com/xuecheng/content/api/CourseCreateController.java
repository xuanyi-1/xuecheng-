package com.xuecheng.content.api;

import com.xuecheng.content.dto.CourseCreateRequest;
import com.xuecheng.content.service.CourseCreateService;
import com.xuecheng.content.vo.CourseCategoryVO;
import com.xuecheng.content.vo.CourseCreatedVO;
import com.xuecheng.content.vo.ErrorVO;
import java.util.List;
import javax.validation.Valid;
import com.xuecheng.content.dto.CourseEditRequest;
import com.xuecheng.content.vo.CourseDetailVO;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile("local")
public class CourseCreateController {

    private final CourseCreateService courses;

    public CourseCreateController(CourseCreateService courses) {
        this.courses = courses;
    }

    @GetMapping("/course-category/tree-nodes")
    public List<CourseCategoryVO> categoryTree() {
        return courses.categoryTree();
    }

    @PostMapping("/course")
    @ResponseStatus(HttpStatus.CREATED)
    public CourseCreatedVO create(@AuthenticationPrincipal Jwt jwt,
                                 @Valid @RequestBody CourseCreateRequest request) {
        return courses.create(companyId(jwt), request);
    }

    @GetMapping("/course/{id}")
    public CourseDetailVO detail(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        return courses.detail(companyId(jwt), id);
    }

    @PutMapping("/course")
    public CourseDetailVO update(@AuthenticationPrincipal Jwt jwt,
                                 @Valid @RequestBody CourseEditRequest request) {
        return courses.update(companyId(jwt), request);
    }

    private long companyId(Jwt jwt) {
        return Long.parseLong(jwt.getClaimAsString("company_id"));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorVO> businessError(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatus()).body(new ErrorVO(error.getReason()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorVO validationError(MethodArgumentNotValidException error) {
        FieldError field = error.getBindingResult().getFieldError();
        String message = field == null ? "课程资料有误" : field.getField() + " " + field.getDefaultMessage();
        return new ErrorVO(message);
    }
}
