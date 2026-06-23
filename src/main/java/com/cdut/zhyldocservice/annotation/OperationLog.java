package com.cdut.zhyldocservice.annotation;

import java.lang.annotation.*;

/**
 * 操作日志注解
 * 用于记录用户操作日志
 * @author 32032
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperationLog {
    
    /**
     * 模块名称
     */
    String module() default "";
    
    /**
     * 操作类型：CREATE, UPDATE, DELETE, QUERY, EXPORT, LOGIN, LOGOUT
     */
    String type() default "";
    
    /**
     * 操作描述
     */
    String description() default "";
    
    /**
     * 是否保存请求参数
     */
    boolean saveRequestData() default true;
    
    /**
     * 是否保存响应数据
     */
    boolean saveResponseData() default false;
}
