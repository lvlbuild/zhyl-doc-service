package com.cdut.zhyldocservice.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 干预记录响应VO
 * 用于返回干预记录信息
 */
@Data
public class InterventionRecordVO {
    
    /**
     * 干预ID
     */
    private Long interventionId;
    
    /**
     * 随访记录ID
     */
    private Long recordId;
    
    /**
     * 随访内容摘要
     */
    private String followupContent;
    
    /**
     * 老人ID
     */
    private Long elderId;
    
    /**
     * 老人姓名
     */
    private String elderName;
    
    /**
     * 医生ID
     */
    private Long doctorId;
    
    /**
     * 医生姓名
     */
    private String doctorName;
    
    /**
     * 干预类型
     */
    private String interventionType;
    
    /**
     * 干预类型描述
     */
    private String interventionTypeDesc;
    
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