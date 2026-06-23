package com.cdut.zhyldocservice.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账户实体类
 * 对应数据库表：account
 */
@Data
public class Account {
    
    /**
     * 账户ID（主键）
     */
    private Long accountId;
    
    /**
     * 用户ID（外键，关联user表，一对一）
     */
    private Long userId;
    
    /**
     * 账户余额
     */
    private BigDecimal balance;
    
    /**
     * 账户类型
     * ELDER: 老人账户
     * DOCTOR: 医生账户
     * PERSONAL: 个人账户
     */
    private String type;
    
    /**
     * 账户状态
     * 1: 正常
     * 0: 禁用
     */
    private Integer status;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}