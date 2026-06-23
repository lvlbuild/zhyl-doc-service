package com.cdut.zhyldocservice.util;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.io.Serializable;

/**
 * 统一返回结果类
 * 用于封装所有接口的返回数据
 * @param <T> 数据类型
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Result<T> implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 状态码
     */
    private Integer code;
    
    /**
     * 提示信息
     */
    private String message;
    
    /**
     * 返回数据
     */
    private T data;
    
    /**
     * 时间戳
     */
    private Long timestamp = System.currentTimeMillis();
    
    /**
     * 成功状态码
     */
    public static final int SUCCESS_CODE = 200;
    
    /**
     * 失败状态码
     */
    public static final int FAIL_CODE = 500;
    
    /**
     * 未登录状态码
     */
    public static final int UNAUTHORIZED_CODE = 401;
    
    /**
     * 无权限状态码
     */
    public static final int FORBIDDEN_CODE = 403;
    
    /**
     * 私有构造方法
     */
    private Result() {
    }
    
    /**
     * 成功返回（带数据）
     * @param data 返回数据
     * @return 返回结果
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(SUCCESS_CODE);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }
    
    /**
     * 成功返回（带数据和提示信息）
     * @param data 返回数据
     * @param message 提示信息
     * @return 返回结果
     */
    public static <T> Result<T> success(T data, String message) {
        Result<T> result = new Result<>();
        result.setCode(SUCCESS_CODE);
        result.setMessage(message);
        result.setData(data);
        return result;
    }
    
    /**
     * 失败返回
     * @param message 错误信息
     * @return 返回结果
     */
    public static <T> Result<T> fail(String message) {
        Result<T> result = new Result<>();
        result.setCode(FAIL_CODE);
        result.setMessage(message);
        return result;
    }
    
    /**
     * 失败返回（带状态码）
     * @param code 状态码
     * @param message 错误信息
     * @return 返回结果
     */
    public static <T> Result<T> fail(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
    
    /**
     * 未登录返回
     * @param message 错误信息
     * @return 返回结果
     */
    public static <T> Result<T> unauthorized(String message) {
        Result<T> result = new Result<>();
        result.setCode(UNAUTHORIZED_CODE);
        result.setMessage(message);
        return result;
    }
    
    /**
     * 无权限返回
     * @param message 错误信息
     * @return 返回结果
     */
    public static <T> Result<T> forbidden(String message) {
        Result<T> result = new Result<>();
        result.setCode(FORBIDDEN_CODE);
        result.setMessage(message);
        return result;
    }
}