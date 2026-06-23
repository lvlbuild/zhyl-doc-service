package com.cdut.zhyldocservice.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 健康评估实体类
 * 对应数据库表：health_assessment
 */
@Data
public class HealthAssessment {
    
    /**
     * 评估ID（主键）
     */
    private Long assessmentId;
    
    /**
     * 老人ID（外键，关联elder表）
     */
    private Long elderId;
    
    /**
     * 医生ID（外键，关联doctor表）
     */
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
    private String assessmentType;
    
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
     * LOW: 低风险
     * MEDIUM: 中风险
     * HIGH: 高风险
     */
    private String riskLevel;
    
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