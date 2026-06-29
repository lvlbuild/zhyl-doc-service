package com.cdut.zhyldocservice.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库表：user
 */
@Data
public class User {
    
    /**
     * 用户ID（主键）
     */
    private Long userId;
    
    /**
     * 用户名（唯一）
     */
    private String username;
    
    /**
     * 密码哈希值（bcrypt加密）
     */
    private String passwordHash;
    
    /**
     * 用户角色
     * DOCTOR: 医生
     * ELDER: 老人
     * ADMIN: 管理员
     */
    private String role;
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 头像URL
     */
    private String avatar;
    
    /**
     * 账号状态
     * 1: 正常
     * 0: 禁用
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}