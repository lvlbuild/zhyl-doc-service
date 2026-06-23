package com.cdut.zhyldocservice.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 健康档案响应VO
 * 用于返回健康档案信息
 */
@Data
public class HealthRecordVO {
    
    /**
     * 档案ID
     */
    private Long recordId;
    
    /**
     * 老人ID
     */
    private Long elderId;
    
    /**
     * 老人姓名
     */
    private String elderName;
    
    /**
     * 身高（厘米）
     */
    private BigDecimal height;
    
    /**
     * 体重（千克）
     */
    private BigDecimal weight;
    
    /**
     * BMI指数
     */
    private BigDecimal bmi;
    
    /**
     * 收缩压（mmHg）
     */
    private Integer systolicPressure;
    
    /**
     * 舒张压（mmHg）
     */
    private Integer diastolicPressure;
    
    /**
     * 血压状态
     */
    private String bloodPressureStatus;
    
    /**
     * 心率（次/分钟）
     */
    private Integer heartRate;
    
    /**
     * 心率状态
     */
    private String heartRateStatus;
    
    /**
     * 血糖（mmol/L）
     */
    private BigDecimal bloodSugar;
    
    /**
     * 血糖状态
     */
    private String bloodSugarStatus;
    
    /**
     * 慢性病史
     */
    private String chronicDisease;
    
    /**
     * 记录时间
     */
    private LocalDateTime recordTime;
    
    /**
     * 异常指标列表
     */
    private List<String> abnormalIndicators;
}