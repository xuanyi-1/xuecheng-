package com.xuecheng.content.api;

import com.xuecheng.content.vo.ErrorVO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ContentErrorHandler {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorVO> businessError(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatus()).body(new ErrorVO(error.getReason()));
    }

    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorVO validationError(BindException error) {
        return invalidFields(error.getBindingResult());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorVO validationError(MethodArgumentNotValidException error) {
        return invalidFields(error.getBindingResult());
    }

    private ErrorVO invalidFields(BindingResult result) {
        FieldError field = result.getFieldError();
        return new ErrorVO(field == null ? "请求参数校验失败" : field.getField() + " " + field.getDefaultMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorVO malformedBody() {
        return new ErrorVO("请提交格式正确的 JSON");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorVO invalidParameterType(MethodArgumentTypeMismatchException error) {
        return new ErrorVO(error.getName() + " 格式错误");
    }
}
