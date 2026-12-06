package com.xuecheng.auth.api;

import com.xuecheng.auth.dto.LoginRequest;
import com.xuecheng.auth.service.LoginService;
import com.xuecheng.auth.service.OrganizationLoginService;
import com.xuecheng.auth.vo.ErrorVO;
import com.xuecheng.auth.vo.LoginTokenVO;
import com.xuecheng.auth.vo.StudentProfileVO;
import javax.validation.Valid;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
public class LoginController {

    private final LoginService logins;

    private final OrganizationLoginService organizations;

    public LoginController(LoginService logins, OrganizationLoginService organizations) {
        this.logins = logins;
        this.organizations = organizations;
    }

    @PostMapping("/organization/login")
    public ResponseEntity<LoginTokenVO> organizationLogin(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new LoginTokenVO(organizations.login(request)));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginTokenVO> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new LoginTokenVO(logins.login(request)));
    }

    @GetMapping("/me")
    public StudentProfileVO me(@AuthenticationPrincipal Jwt jwt) {
        return new StudentProfileVO(
                jwt.getSubject(),
                jwt.getClaimAsString("preferred_username"),
                jwt.getClaimAsString("name"));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorVO> loginError(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatus())
                .body(new ErrorVO(error.getReason()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorVO invalidRequest(MethodArgumentNotValidException error) {
        FieldError fieldError = error.getBindingResult().getFieldError();
        String message = fieldError == null ? "登录资料有误" : fieldError.getDefaultMessage();
        return new ErrorVO(message);
    }
}
