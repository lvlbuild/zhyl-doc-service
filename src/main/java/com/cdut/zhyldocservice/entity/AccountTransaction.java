package com.cdut.zhyldocservice.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账户流水实体类
 * 对应数据库表：account_transaction
 */
@Data
public class AccountTransaction {
    
    /**
     * 流水ID（主键）
     */
    private Long txId;
    
    /**
     * 账户ID（外键，关联account表）
     */
    private Long accountId;
    
    /**
     * 交易金额
     * 正数表示收入（充值、退款）
     * 负数表示支出（消费）
     */
    private BigDecimal amount;
    
    /**
     * 交易类型
     * RECHARGE: 充值
     * CONSUME: 消费
     * REFUND: 退款
     */
    private String txType;
    
    /**
     * 交易描述
     */
    private String description;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}