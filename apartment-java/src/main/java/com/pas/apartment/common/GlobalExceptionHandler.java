package com.pas.apartment.common;

import com.pas.apartment.constant.BusinessCode;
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
 * 全局异常处理器：统一处理，所有 Controller 的异常都会自动到这里处理
 * 所有 Controller 的异常都到这里来，翻译成统一的 JSON 格式再返回给前端。
 * 没有它，你要么每个方法写一堆重复的 try-catch，
 * 要么前端收到各种格式的错误响应无法处理。
 */

 /**
  * // 如果不处理，Spring 默认返回给前端的是：
    {
    "timestamp": "2026-06-07T10:00:00",
    "status": 500,
    "error": "Internal Server Error",
    "message": "Connection refused: localhost:3306",   ← 数据库地址暴露了！
    "trace": "com.mysql.cj.jdbc.exceptions...           ← 堆栈信息全暴露！
        at com.pas.apartment.mapper.RoomMapper.selectById(RoomMapper.java:42)
        at com.pas.apartment.service.impl.RoomServiceImpl.getDetail(...)"
    "path": "/api/rooms/999"
    }
    // 黑客看到这个就知道你用的是 MySQL、端口3306、项目结构...

    // GlobalExceptionHandler 处理后：
    { "code": 500, "msg": "系统内部错误", "data": null }
    // 只告诉前端"出错了"，不泄露任何技术细节 ✅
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
        return R.fail(BusinessCode.PARAM_ERROR, message);
    }

    @ExceptionHandler(BindException.class)
    public R<Void> handleBindException(BindException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String message = fieldError != null ? fieldError.getDefaultMessage() : "参数绑定失败";
        return R.fail(BusinessCode.PARAM_ERROR, message);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public R<Void> handleUnauthorizedException(UnauthorizedException e) {
        return R.fail(BusinessCode.UNAUTHORIZED, "未授权: " + e.getMessage());
    }

    @ExceptionHandler(ForbiddenException.class)
    public R<Void> handleForbiddenException(ForbiddenException e) {
        return R.fail(BusinessCode.FORBIDDEN, "禁止访问: " + e.getMessage());
    }

    @ExceptionHandler(NotFoundException.class)
    public R<Void> handleNotFoundException(NotFoundException e) {
        return R.fail(BusinessCode.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public R<Void> handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常: " + request.getRequestURI(), e);
        return R.fail(BusinessCode.SYSTEM_ERROR, "系统内部错误");
    }
}