package com.cdut.zhyldocservice.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

/**
 * 随访统计响应VO
 * 用于返回随访统计信息
 */
@Data
public class FollowupStatisticsVO {
    
    /**
     * 随访计划总数
     */
    private Integer totalPlanCount;
    
    /**
     * 进行中的计划数
     */
    private Integer activePlanCount;
    
    /**
     * 已完成的计划数
     */
    private Integer finishedPlanCount;
    
    /**
     * 已取消的计划数
     */
    private Integer cancelledPlanCount;
    
    /**
     * 随访记录总数
     */
    private Integer totalRecordCount;
    
    /**
     * 随访完成率（百分比）
     */
    private Double completionRate;
    
    /**
     * 即将到期的计划数（3天内）
     */
    private Integer expiringPlanCount;
    
    /**
     * 按随访方式统计
     * key: 随访方式，value: 数量
     */
    private Map<String, Integer> methodStatistics;
    
    /**
     * 按计划状态统计
     * key: 状态，value: 数量
     */
    private Map<String, Integer> statusStatistics;
}