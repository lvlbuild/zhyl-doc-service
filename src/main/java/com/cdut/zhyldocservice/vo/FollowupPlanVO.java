package com.cdut.zhyldocservice.vo;

import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 随访计划响应VO
 * 用于返回随访计划信息
 */
@Data
public class FollowupPlanVO {
    
    /**
     * 计划ID
     */
    private Long planId;
    
    /**
     * 老人ID
     */
    private Long elderId;
    
    /**
     * 老人姓名
     */
    private String elderName;
    
    /**
     * 医生ID
     */
    private Long doctorId;
    
    /**
     * 医生姓名
     */
    private String doctorName;
    
    /**
     * 随访类型
     */
    private String planType;
    
    /**
     * 计划开始日期
     */
    private LocalDate startDate;
    
    /**
     * 计划结束日期
     */
    private LocalDate endDate;
    
    /**
     * 随访频率
     */
    private String frequency;
    
    /**
     * 计划状态
     */
    private String status;
    
    /**
     * 计划状态描述
     */
    private String statusDesc;
    
    /**
     * 已完成随访次数
     */
    private Integer completedCount;
    
    /**
     * 是否即将到期（3天内）
     */
    private Boolean expiringSoon;
}