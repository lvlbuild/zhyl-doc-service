package com.cdut.zhyldocservice.vo;

import lombok.Data;
import java.util.List;

/**
 * 老人服务记录汇总VO
 * 用于返回老人绑定的全部服务记录
 */
@Data
public class ElderServiceSummaryVO {
    
    /**
     * 老人ID
     */
    private Long elderId;
    
    /**
     * 老人姓名
     */
    private String elderName;
    
    /**
     * 责任医生ID
     */
    private Long doctorId;
    
    /**
     * 责任医生姓名
     */
    private String doctorName;
    
    /**
     * 服务状态
     */
    private String serviceStatus;
    
    /**
     * 服务状态描述
     */
    private String serviceStatusDesc;
    
    /**
     * 随访计划数量
     */
    private Integer followupPlanCount;
    
    /**
     * 随访记录数量
     */
    private Integer followupRecordCount;
    
    /**
     * 健康评估数量
     */
    private Integer assessmentCount;
    
    /**
     * 健康预警数量
     */
    private Integer alertCount;
    
    /**
     * 干预记录数量
     */
    private Integer interventionCount;
}