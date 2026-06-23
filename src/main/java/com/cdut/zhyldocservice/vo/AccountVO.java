package com.cdut.zhyldocservice.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账户信息响应VO
 * 用于返回账户信息
 */
@Data
public class AccountVO {
    
    /**
     * 账户ID
     */
    private Long accountId;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 账户余额
     */
    private BigDecimal balance;
    
    /**
     * 账户类型
     */
    private String type;
    
    /**
     * 账户类型描述
     */
    private String typeDesc;
    
    /**
     * 账户状态
     */
    private Integer status;
    
    /**
     * 账户状态描述
     */
    private String statusDesc;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}