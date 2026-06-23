package com.cdut.zhyldocservice.vo;

import lombok.Data;
import java.util.Map;

/**
 * 预警统计响应VO
 * 用于返回预警统计信息
 */
@Data
public class AlertStatisticsVO {
    
    /**
     * 预警总数
     */
    private Integer totalCount;
    
    /**
     * 未处理预警数
     */
    private Integer unhandledCount;
    
    /**
     * 已处理预警数
     */
    private Integer handledCount;
    
    /**
     * 按预警级别统计
     * key: 预警级别（INFO/WARNING/DANGER）
     * value: 数量
     */
    private Map<String, Integer> levelStatistics;
    
    /**
     * 按老人统计（预警数量前10）
     * key: 老人ID
     * value: 数量
     */
    private Map<Long, Integer> elderStatistics;
}