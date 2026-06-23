package com.cdut.zhyldocservice.vo;

import lombok.Data;

/**
 * 登录响应VO
 * 用于返回登录结果
 */
@Data
public class LoginVO {
    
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
     * JWT令牌
     */
    private String token;
    
    /**
     * 令牌过期时间（毫秒）
     */
    private Long expiration;
    
    /**
     * 医生ID（如果是医生角色）
     */
    private Long doctorId;
    
    /**
     * 医生姓名（如果是医生角色）
     */
    private String doctorName;
    
    /**
     * 老人ID（如果是老人角色）
     */
    private Long elderId;
    
    /**
     * 老人姓名（如果是老人角色）
     */
    private String elderName;
}