package com.cdut.zhyldocservice.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 账户统计响应VO
 * 用于返回账户统计信息
 */
@Data
public class AccountStatisticsVO {
    
    /**
     * 当前余额
     */
    private BigDecimal balance;
    
    /**
     * 累计充值总额
     */
    private BigDecimal totalRecharge;
    
    /**
     * 累计消费总额
     */
    private BigDecimal totalConsume;
    
    /**
     * 累计退款总额
     */
    private BigDecimal totalRefund;
    
    /**
     * 各类型交易统计
     * key: 交易类型
     * value: {total_amount, count}
     */
    private Map<String, Object> typeStatistics;
}