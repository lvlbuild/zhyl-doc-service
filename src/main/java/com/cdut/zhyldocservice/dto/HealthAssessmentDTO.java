package com.cdut.zhyldocservice.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

/**
 * 健康评估请求DTO
 * 用于接收健康评估参数
 */
@Data
public class HealthAssessmentDTO {
    
    /**
     * 评估ID（编辑时必填）
     */
    private Long assessmentId;
    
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
     * 评估类型
     * ADL: 日常生活自理能力评估
     * MMSE: 简易智力状态检查
     * FALL_RISK: 跌倒风险评估
     * NUTRITION: 营养状况评估
     * DEPRESSION: 抑郁评估
     * PRESSURE_SORE: 压疮风险评估
     * PAIN: 疼痛评估
     */
    @NotBlank(message = "评估类型不能为空")
    private String assessmentType;
    
    /**
     * 量表原始得分
     */
    @NotNull(message = "原始得分不能为空")
    private Integer rawScore;
    
    /**
     * 最高分（用于计算标准化分数）
     */
    @NotNull(message = "最高分不能为空")
    private Integer maxScore;
}