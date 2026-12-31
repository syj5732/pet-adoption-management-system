package com.pet.adopt.exception;

import com.pet.adopt.common.R;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Objects;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CustomException.class)
    public R<?> handleCustomException(CustomException e, HttpServletRequest request) {
        log.warn("业务异常拦截 -> 路径: [{}], 原因: [{}]", request.getRequestURI(), e.getMessage());
        return R.error(e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<?> handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        String errorMsg = Objects.requireNonNull(e.getBindingResult().getFieldError()).getDefaultMessage();
        log.warn("参数校验异常 -> 路径: [{}], 提示: [{}]", request.getRequestURI(), errorMsg);
        return R.error(errorMsg);
    }

    @ExceptionHandler(BindException.class)
    public R<?> handleBindException(BindException e, HttpServletRequest request) {
        String errorMsg = Objects.requireNonNull(e.getBindingResult().getFieldError()).getDefaultMessage();
        log.warn("参数绑定异常 -> 路径: [{}], 提示: [{}]", request.getRequestURI(), errorMsg);
        return R.error(errorMsg);
    }

    @ExceptionHandler(Exception.class)
    public R<?> handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常 -> 路径: [{}], 错误信息: [{}]", request.getRequestURI(), e.getMessage());
        return R.error("系统开小差了，请联系系统管理员处理！");
    }
}
