package com.cdut.zhyldocservice.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 健康预警查询DTO
 * 用于接收预警查询参数
 */
@Data
public class HealthAlertQueryDTO {
    
    /**
     * 页码（默认1）
     */
    private Integer pageNum = 1;
    
    /**
     * 每页数量（默认10）
     */
    private Integer pageSize = 10;
    
    /**
     * 老人ID
     */
    private Long elderId;
    
    /**
     * 预警级别
     * INFO: 普通
     * WARNING: 警告
     * DANGER: 紧急
     */
    private String alertLevel;
    
    /**
     * 处理状态
     * 0: 未处理
     * 1: 已处理
     */
    private Integer handled;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
}