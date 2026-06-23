package com.cdut.zhyldocservice.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 健康评估统计响应VO
 * 用于返回评估统计信息
 */
@Data
public class AssessmentStatisticsVO {
    
    /**
     * 评估总数
     */
    private Integer totalCount;
    
    /**
     * 按风险等级统计
     * key: 风险等级
     * value: 数量
     */
    private Map<String, Integer> riskLevelStatistics;
    
    /**
     * 按评估类型统计
     * key: 评估类型
     * value: 数量
     */
    private Map<String, Integer> typeStatistics;
}