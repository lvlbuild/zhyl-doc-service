package com.cdut.zhyldocservice.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;

/**
 * 随访计划请求DTO
 * 用于接收随访计划参数
 */
@Data
public class FollowupPlanDTO {
    
    /**
     * 计划ID（编辑时必填）
     */
    private Long planId;
    
    /**
     * 老人ID
     */
    @NotNull(message = "老人ID不能为空")
    private Long elderId;
    
    /**
     * 医生ID
     */
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;
    
    /**
     * 随访类型
     * 例如：常规随访、专项随访、紧急随访
     */
    @NotBlank(message = "随访类型不能为空")
    private String planType;
    
    /**
     * 计划开始日期
     */
    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;
    
    /**
     * 计划结束日期
     */
    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;
    
    /**
     * 随访频率
     * 例如：每周、每两周、每月、每季度
     */
    @NotBlank(message = "随访频率不能为空")
    private String frequency;
    
    /**
     * 计划状态
     * ACTIVE: 进行中
     * FINISHED: 已完成
     * CANCELLED: 已取消
     */
    private String status;
}