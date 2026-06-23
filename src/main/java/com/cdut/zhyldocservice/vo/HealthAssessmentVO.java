package com.cdut.zhyldocservice.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 健康评估响应VO
 * 用于返回健康评估信息
 */
@Data
public class HealthAssessmentVO {
    
    /**
     * 评估ID
     */
    private Long assessmentId;
    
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
     * 评估类型
     */
    private String assessmentType;
    
    /**
     * 评估类型描述
     */
    private String assessmentTypeDesc;
    
    /**
     * 量表原始得分
     */
    private Integer rawScore;
    
    /**
     * 风险分数（标准化，0-100）
     */
    private Integer riskScore;
    
    /**
     * 风险等级
     */
    private String riskLevel;
    
    /**
     * 风险等级描述
     */
    private String riskLevelDesc;
    
    /**
     * 评估结果/结论
     */
    private String result;
    
    /**
     * 健康建议
     */
    private String advice;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}