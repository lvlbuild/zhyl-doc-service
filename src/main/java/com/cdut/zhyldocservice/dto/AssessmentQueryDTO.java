package com.cdut.zhyldocservice.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 健康评估查询DTO
 * 用于接收健康评估查询参数
 */
@Data
public class AssessmentQueryDTO {
    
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
     * 评估类型
     */
    private String assessmentType;
    
    /**
     * 风险等级
     */
    private String riskLevel;
    
    /**
     * 开始时间
     */
    private LocalDateTime startTime;
    
    /**
     * 结束时间
     */
    private LocalDateTime endTime;
}