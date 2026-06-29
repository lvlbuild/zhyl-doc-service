package com.cdut.zhyldocservice.vo;

import lombok.Data;

/**
 * 注册响应VO
 * 用于返回注册结果
 */
@Data
public class RegisterVO {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 用户角色
     */
    private String role;
    
    /**
     * JWT令牌（注册成功后自动登录）
     */
    private String token;
    
    /**
     * 令牌过期时间（毫秒）
     */
    private Long expiration;
    
    /**
     * 医生ID
     */
    private Long doctorId;
    
    /**
     * 医生姓名
     */
    private String doctorName;
}