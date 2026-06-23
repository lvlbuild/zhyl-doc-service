package com.cdut.zhyldocservice.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/**
 * 随访记录请求DTO
 * 用于接收随访记录参数
 */
@Data
public class FollowupRecordDTO {
    
    /**
     * 记录ID（编辑时必填）
     */
    private Long recordId;
    
    /**
     * 随访计划ID
     */
    @NotNull(message = "随访计划ID不能为空")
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
     * 随访内容
     * 包含随访方式：上门、电话、门诊、视频
     */
    @NotBlank(message = "随访内容不能为空")
    private String content;
    
    /**
     * 随访结果
     */
    @NotBlank(message = "随访结果不能为空")
    private String result;
    
    /**
     * 随访时间
     */
    private LocalDateTime followupTime;
}