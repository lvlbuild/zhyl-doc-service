package com.cdut.zhyldocservice.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 干预记录查询DTO
 * 用于接收干预记录查询参数
 */
@Data
public class InterventionQueryDTO {
    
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
     * 随访记录ID
     */
    private Long recordId;
    
    /**
     * 干预类型
     */
    private String interventionType;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
}