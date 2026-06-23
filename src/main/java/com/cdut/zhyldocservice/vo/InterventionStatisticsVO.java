package com.cdut.zhyldocservice.vo;

import lombok.Data;
import java.util.Map;

/**
 * 干预统计响应VO
 * 用于返回干预统计信息
 */
@Data
public class InterventionStatisticsVO {
    
    /**
     * 干预总数
     */
    private Integer totalCount;
    
    /**
     * 按干预类型统计
     * key: 干预类型
     * value: 数量
     */
    private Map<String, Integer> typeStatistics;
}