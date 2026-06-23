package com.cdut.zhyldocservice.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 账户流水查询DTO
 * 用于接收流水查询参数
 */
@Data
public class TransactionQueryDTO {
    
    /**
     * 页码（默认1）
     */
    private Integer pageNum = 1;
    
    /**
     * 每页数量（默认10）
     */
    private Integer pageSize = 10;
    
    /**
     * 账户ID
     */
    private Long accountId;
    
    /**
     * 交易类型
     * RECHARGE: 充值
     * CONSUME: 消费
     * REFUND: 退款
     */
    private String txType;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
}