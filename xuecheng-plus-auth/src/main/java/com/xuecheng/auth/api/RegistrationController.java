package com.xuecheng.auth.api;

import com.xuecheng.auth.dto.RegistrationRequest;
import com.xuecheng.auth.service.RegistrationService;
import com.xuecheng.auth.service.local.LocalVerificationCodeService;
import java.util.Collections;
import java.util.Map;
import javax.validation.Valid;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@Profile("local")
public class RegistrationController {

    private final LocalVerificationCodeService verificationCodes;
    private final RegistrationService registrations;

    public RegistrationController(LocalVerificationCodeService verificationCodes,
                                  RegistrationService registrations) {
        this.verificationCodes = verificationCodes;
        this.registrations = registrations;
    }

    @PostMapping("/checkcode/phone")
    public Map<String, String> sendCode(@RequestParam("param1") String phone) {
        return Collections.singletonMap("key", verificationCodes.issue(phone));
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> register(@Valid @RequestBody RegistrationRequest request) {
        registrations.createStudent(request);
        return Collections.singletonMap("status", "OK");
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> businessError(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatus())
            .body(Collections.singletonMap("errMessage", error.getReason()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> validationError(MethodArgumentNotValidException error) {
        FieldError fieldError = error.getBindingResult().getFieldError();
        String message = fieldError == null ? "注册资料有误" : fieldError.getDefaultMessage();
        return Collections.singletonMap("errMessage", message);
    }
}
