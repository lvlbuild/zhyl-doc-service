package com.cdut.zhyldocservice.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

/**
 * 干预记录请求DTO
 * 用于接收干预记录参数
 */
@Data
public class InterventionRecordDTO {
    
    /**
     * 干预ID（编辑时必填）
     */
    private Long interventionId;
    
    /**
     * 随访记录ID
     */
    @NotNull(message = "随访记录ID不能为空")
    private Long recordId;
    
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
     * 干预类型
     * MEDICATION: 用药调整
     * DIET: 饮食指导
     * PSYCHOLOGICAL: 心理干预
     * REHABILITATION: 康复指导
     * REFERRAL: 转诊建议
     */
    @NotBlank(message = "干预类型不能为空")
    private String interventionType;
    
    /**
     * 干预描述
     */
    @NotBlank(message = "干预描述不能为空")
    private String description;
    
    /**
     * 实施效果
     */
    private String effect;
}