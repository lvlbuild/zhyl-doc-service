package com.cdut.zhyldocservice.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 健康档案实体类
 * 对应数据库表：health_record
 */
@Data
public class HealthRecord {
    
    /**
     * 档案ID（主键）
     */
    private Long recordId;
    
    /**
     * 老人ID（外键，关联elder表）
     */
    private Long elderId;
    
    /**
     * 身高（厘米）
     */
    private BigDecimal height;
    
    /**
     * 体重（千克）
     */
    private BigDecimal weight;
    
    /**
     * 收缩压（mmHg）
     */
    private Integer systolicPressure;
    
    /**
     * 舒张压（mmHg）
     */
    private Integer diastolicPressure;
    
    /**
     * 心率（次/分钟）
     */
    private Integer heartRate;
    
    /**
     * 血糖（mmol/L）
     */
    private BigDecimal bloodSugar;
    
    /**
     * 慢性病史
     */
    private String chronicDisease;
    
    /**
     * 记录时间
     */
    private LocalDateTime recordTime;
}