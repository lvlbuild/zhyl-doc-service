package com.cdut.zhyldocservice.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;

/**
 * 账户交易请求DTO
 * 用于接收充值、消费、退款参数
 */
@Data
public class AccountTransactionDTO {
    
    /**
     * 账户ID
     */
    @NotNull(message = "账户ID不能为空")
    private Long accountId;
    
    /**
     * 交易金额（正数）
     */
    @NotNull(message = "交易金额不能为空")
    @DecimalMin(value = "0.01", message = "交易金额必须大于0")
    private BigDecimal amount;
    
    /**
     * 交易类型
     * RECHARGE: 充值
     * CONSUME: 消费
     * REFUND: 退款
     */
    @NotNull(message = "交易类型不能为空")
    private String txType;
    
    /**
     * 交易描述
     */
    private String description;
}