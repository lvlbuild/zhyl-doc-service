package com.cdut.zhyldocservice.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 账户流水响应VO
 * 用于返回流水信息
 */
@Data
public class AccountTransactionVO {
    
    /**
     * 流水ID
     */
    private Long txId;
    
    /**
     * 账户ID
     */
    private Long accountId;
    
    /**
     * 交易金额
     */
    private BigDecimal amount;
    
    /**
     * 交易类型
     */
    private String txType;
    
    /**
     * 交易类型描述
     */
    private String txTypeDesc;
    
    /**
     * 交易描述
     */
    private String description;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}