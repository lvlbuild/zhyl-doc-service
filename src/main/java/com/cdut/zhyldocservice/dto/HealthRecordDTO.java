package com.cdut.zhyldocservice.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 健康档案请求DTO
 * 用于接收健康档案参数
 */
@Data
public class HealthRecordDTO {
    
    /**
     * 档案ID（编辑时必填）
     */
    private Long recordId;
    
    /**
     * 老人ID
     */
    @NotNull(message = "老人ID不能为空")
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