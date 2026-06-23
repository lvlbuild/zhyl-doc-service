package com.cdut.zhyldocservice.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

/**
 * 老人服务状态DTO
 * 用于分配责任医生、标记服务状态
 */
@Data
public class ElderServiceStatusDTO {
    
    /**
     * 老人ID
     */
    @NotNull(message = "老人ID不能为空")
    private Long elderId;
    
    /**
     * 责任医生ID
     */
    private Long doctorId;
    
    /**
     * 服务状态
     * ACTIVE: 在管
     * PAUSED: 暂停
     * TERMINATED: 终止
     */
    private String serviceStatus;
}