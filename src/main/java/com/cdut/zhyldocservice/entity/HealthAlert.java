package com.cdut.zhyldocservice.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 健康预警实体类
 * 对应数据库表：health_alert
 */
@Data
public class HealthAlert {
    
    /**
     * 预警ID（主键）
     */
    private Long alertId;
    
    /**
     * 老人ID（外键，关联elder表）
     */
    private Long elderId;
    
    /**
     * 预警类型
     * 例如：BLOOD_PRESSURE（血压）、BLOOD_SUGAR（血糖）、HEART_RATE（心率）
     */
    private String alertType;
    
    /**
     * 预警级别
     * INFO: 普通
     * WARNING: 警告
     * DANGER: 紧急
     */
    private String alertLevel;
    
    /**
     * 预警消息
     */
    private String message;
    
    /**
     * 处理状态
     * 0: 未处理
     * 1: 已处理
     */
    private Integer handled;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}