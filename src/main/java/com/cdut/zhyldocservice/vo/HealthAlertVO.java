package com.cdut.zhyldocservice.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 健康预警响应VO
 * 用于返回健康预警信息
 */
@Data
public class HealthAlertVO {
    
    /**
     * 预警ID
     */
    private Long alertId;
    
    /**
     * 老人ID
     */
    private Long elderId;
    
    /**
     * 老人姓名
     */
    private String elderName;
    
    /**
     * 预警类型
     */
    private String alertType;
    
    /**
     * 预警类型描述
     */
    private String alertTypeDesc;
    
    /**
     * 预警级别
     */
    private String alertLevel;
    
    /**
     * 预警级别描述
     */
    private String alertLevelDesc;
    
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
     * 处理状态描述
     */
    private String handledDesc;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
}