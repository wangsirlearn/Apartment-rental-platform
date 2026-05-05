package com.pas.apartment.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;

@RestControllerAdvice
/**
 * @RestControllerAdvice
 * - 注解：作用于所有 @RestController，统一处理异常
 * - 返回 JSON 格式（而非视图）
 *
 * 用户请求 → Controller → 发生异常
 *                             ↓
 *                    寻找 @ExceptionHandler
 *                             ↓
 *               GlobalExceptionHandler.handleXxxException()
 *                             ↓
 *                    返回 R.fail(...) → JSON 响应给前端
 * 总结：它就像一个全局拦截器，把分散在各处的异常处理代码集中起来，保证所有接口返回格式统一。
 *
 *
 * 统一处理，所有 Controller 的异常都会自动到这里处理
 */
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public R<Void> handleBusinessException(BusinessException e, HttpServletRequest request) {
        log.warn("业务异常: {} - {}", request.getRequestURI(), e.getMessage());
        return R.fail(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<Void> handleValidationException(MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError != null ? fieldError.getDefaultMessage() : "参数验证失败";
        return R.fail(400, message);
    }

    @ExceptionHandler(BindException.class)
    public R<Void> handleBindException(BindException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError != null ? fieldError.getDefaultMessage() : "参数绑定失败";
        return R.fail(400, message);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public R<Void> handleUnauthorizedException(UnauthorizedException e) {
        return R.fail(401, "未授权: " + e.getMessage());
    }

    @ExceptionHandler(ForbiddenException.class)
    public R<Void> handleForbiddenException(ForbiddenException e) {
        return R.fail(403, "禁止访问: " + e.getMessage());
    }

    @ExceptionHandler(NotFoundException.class)
    public R<Void> handleNotFoundException(NotFoundException e) {
        return R.fail(404, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public R<Void> handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常: " + request.getRequestURI(), e);
        return R.fail(500, "系统内部错误");
    }
}