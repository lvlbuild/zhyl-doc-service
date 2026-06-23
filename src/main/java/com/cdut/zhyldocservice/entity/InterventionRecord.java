package com.cdut.zhyldocservice.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 干预记录实体类
 * 对应数据库表：intervention_record
 */
@Data
public class InterventionRecord {
    
    /**
     * 干预ID（主键）
     */
    private Long interventionId;
    
    /**
     * 随访记录ID（外键，关联followup_record表）
     */
    private Long recordId;
    
    /**
     * 老人ID（外键，关联elder表）
     */
    private Long elderId;
    
    /**
     * 医生ID（外键，关联doctor表）
     */
    private Long doctorId;
    
    /**
     * 干预类型
     * 例如：用药调整、饮食指导、心理干预、康复指导、转诊建议
     */
    private String interventionType;
    
    /**
     * 干预描述
     */
    private String description;
    
    /**
     * 实施效果
     */
    private String effect;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}