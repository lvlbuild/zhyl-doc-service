package com.cdut.zhyldocservice.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 随访记录响应VO
 * 用于返回随访记录信息
 */
@Data
public class FollowupRecordVO {
    
    /**
     * 记录ID
     */
    private Long recordId;
    
    /**
     * 随访计划ID
     */
    private Long planId;
    
    /**
     * 随访计划类型
     */
    private String planType;
    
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
     * 随访内容
     */
    private String content;
    
    /**
     * 随访方式
     */
    private String followupMethod;
    
    /**
     * 随访结果
     */
    private String result;
    
    /**
     * 随访时间
     */
    private LocalDateTime followupTime;
}