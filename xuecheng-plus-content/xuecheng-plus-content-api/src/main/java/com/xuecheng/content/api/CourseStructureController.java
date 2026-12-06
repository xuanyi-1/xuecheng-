package com.xuecheng.content.api;

import com.xuecheng.content.dto.CourseTeacherSaveRequest;
import com.xuecheng.content.dto.TeachplanSaveRequest;
import com.xuecheng.content.service.CourseStructureService;
import com.xuecheng.content.vo.CourseTeacherVO;
import com.xuecheng.content.vo.ErrorVO;
import com.xuecheng.content.vo.TeachplanNodeVO;
import java.util.List;
import javax.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile("local")
public class CourseStructureController {

    private final CourseStructureService structure;

    public CourseStructureController(CourseStructureService structure) {
        this.structure = structure;
    }

    @GetMapping("/teachplan/{courseId}/tree-nodes")
    public List<TeachplanNodeVO> outline(@AuthenticationPrincipal Jwt jwt, @PathVariable long courseId) {
        return structure.outline(companyId(jwt), courseId);
    }

    @PostMapping("/teachplan")
    public ResponseEntity<TeachplanNodeVO> savePlan(@AuthenticationPrincipal Jwt jwt,
                                                  @Valid @RequestBody TeachplanSaveRequest request) {
        HttpStatus status = request.getId() == null ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(structure.savePlan(companyId(jwt), request));
    }

    @DeleteMapping("/teachplan/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePlan(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        structure.deletePlan(companyId(jwt), id);
    }

    @PostMapping("/teachplan/moveup/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void moveUp(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        structure.movePlan(companyId(jwt), id, -1);
    }

    @PostMapping("/teachplan/movedown/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void moveDown(@AuthenticationPrincipal Jwt jwt, @PathVariable long id) {
        structure.movePlan(companyId(jwt), id, 1);
    }

    @GetMapping("/courseTeacher/list/{courseId}")
    public List<CourseTeacherVO> teachers(@AuthenticationPrincipal Jwt jwt, @PathVariable long courseId) {
        return structure.teachers(companyId(jwt), courseId);
    }

    @PostMapping("/courseTeacher")
    public ResponseEntity<CourseTeacherVO> saveTeacher(@AuthenticationPrincipal Jwt jwt,
                                                      @Valid @RequestBody CourseTeacherSaveRequest request) {
        HttpStatus status = request.getCourseTeacherId() == null ? HttpStatus.CREATED : HttpStatus.OK;
        return ResponseEntity.status(status).body(structure.saveTeacher(companyId(jwt), request));
    }

    @DeleteMapping("/courseTeacher/course/{courseId}/{teacherId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTeacher(@AuthenticationPrincipal Jwt jwt, @PathVariable long courseId, @PathVariable long teacherId) {
        structure.deleteTeacher(companyId(jwt), courseId, teacherId);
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
        return new ErrorVO(field == null ? "课程配置有误" : field.getField() + " " + field.getDefaultMessage());
    }
}
