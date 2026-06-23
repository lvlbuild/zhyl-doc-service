package com.cdut.zhyldocservice.vo;

import lombok.Data;

/**
 * 医生工作台统计数据VO
 * 用于返回医生工作台的统计信息
 */
@Data
public class DoctorDashboardVO {
    
    /**
     * 负责老人总数
     */
    private Integer elderCount;
    
    /**
     * 今日随访数量
     */
    private Integer todayFollowupCount;
    
    /**
     * 待处理预警数量
     */
    private Integer unhandledAlertCount;
    
    /**
     * 本月评估数量
     */
    private Integer monthlyAssessmentCount;
    
    /**
     * 进行中的随访计划数量
     */
    private Integer activePlanCount;
    
    /**
     * 待随访任务数量
     */
    private Integer pendingFollowupCount;
}