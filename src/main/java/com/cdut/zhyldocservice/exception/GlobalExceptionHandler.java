package com.cdut.zhyldocservice.exception;

import com.cdut.zhyldocservice.util.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import java.sql.SQLException;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 统一处理系统异常，敏感信息脱敏
 * @author 32032
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * 手机号脱敏正则
     */
    private static final String PHONE_REGEX = "(1[3-9]\\d{9})";
    
    /**
     * 身份证号脱敏正则
     */
    private static final String ID_CARD_REGEX = "(\\d{17}[\\dXx])";
    
    /**
     * 处理业务异常
     * @param e 业务异常
     * @return 返回结果
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.error("业务异常: {}", e.getMessage());
        return Result.fail(e.getCode(), e.getMessage());
    }
    
    /**
     * 处理SQL异常（防止SQL注入信息泄露）
     * @param e SQL异常
     * @return 返回结果
     */
    @ExceptionHandler(SQLException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleSQLException(SQLException e) {
        log.error("数据库异常: {}", e.getMessage(), e);
        return Result.fail("数据库操作异常，请联系管理员");
    }
    
    /**
     * 处理404异常
     * @param e 404异常
     * @return 返回结果
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result<Void> handleNoHandlerFoundException(NoHandlerFoundException e) {
        log.error("请求路径不存在: {}", e.getRequestURL());
        return Result.fail(404, "请求路径不存在");
    }
    
    /**
     * 处理参数校验异常（@Valid @RequestBody）
     * @param e 参数校验异常
     * @return 返回结果
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.error("参数校验异常: {}", message);
        return Result.fail(400, message);
    }
    
    /**
     * 处理参数绑定异常
     * @param e 参数绑定异常
     * @return 返回结果
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleBindException(BindException e) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.error("参数绑定异常: {}", message);
        return Result.fail(400, message);
    }
    
    /**
     * 处理约束违反异常
     * @param e 约束违反异常
     * @return 返回结果
     */
    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleConstraintViolationException(ConstraintViolationException e) {
        String message = e.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
        log.error("约束违反异常: {}", message);
        return Result.fail(400, message);
    }
    
    /**
     * 处理其他未知异常
     * @param e 异常
     * @return 返回结果
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常: ", e);
        // 对异常信息进行脱敏处理
        String message = desensitizeMessage(e.getMessage());
        return Result.fail("系统内部错误，请联系管理员");
    }
    
    /**
     * 敏感信息脱敏
     * @param message 原始消息
     * @return 脱敏后的消息
     */
    private String desensitizeMessage(String message) {
        if (message == null) {
            return null;
        }
        // 手机号脱敏：138****1234
        message = message.replaceAll(PHONE_REGEX, "$1".substring(0, 3) + "****" + "$1".substring(7));
        // 身份证号脱敏：110***********1234
        message = message.replaceAll(ID_CARD_REGEX, "$1".substring(0, 3) + "***********" + "$1".substring(14));
        return message;
    }
}