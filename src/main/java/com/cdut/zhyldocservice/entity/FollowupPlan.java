package com.cdut.zhyldocservice.entity;

import lombok.Data;
import java.time.LocalDate;

/**
 * 随访计划实体类
 * 对应数据库表：followup_plan
 */
@Data
public class FollowupPlan {
    
    /**
     * 计划ID（主键）
     */
    private Long planId;
    
    /**
     * 老人ID（外键，关联elder表）
     */
    private Long elderId;
    
    /**
     * 医生ID（外键，关联doctor表）
     */
    private Long doctorId;
    
    /**
     * 随访类型
     * 例如：常规随访、专项随访、紧急随访等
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
     * 例如：每周、每两周、每月、每季度等
     */
    private String frequency;
    
    /**
     * 计划状态
     * ACTIVE: 进行中
     * FINISHED: 已完成
     * CANCELLED: 已取消
     */
    private String status;
}