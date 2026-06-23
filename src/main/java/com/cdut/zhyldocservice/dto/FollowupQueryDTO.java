package com.cdut.zhyldocservice.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 随访查询DTO
 * 用于接收随访查询参数
 */
@Data
public class FollowupQueryDTO {
    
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
     * 医生ID
     */
    private Long doctorId;
    
    /**
     * 计划ID
     */
    private Long planId;
    
    /**
     * 计划状态
     * ACTIVE: 进行中
     * FINISHED: 已完成
     * CANCELLED: 已取消
     */
    private String planStatus;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
}