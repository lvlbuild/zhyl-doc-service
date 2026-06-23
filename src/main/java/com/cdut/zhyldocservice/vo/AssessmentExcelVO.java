package com.cdut.zhyldocservice.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 健康评估Excel导出VO
 * 用于Excel导出字段映射
 */
@Data
public class AssessmentExcelVO {
    
    /**
     * 评估ID
     */
    @ExcelProperty("评估ID")
    private Long assessmentId;
    
    /**
     * 老人姓名
     */
    @ExcelProperty("老人姓名")
    private String elderName;
    
    /**
     * 评估类型
     */
    @ExcelProperty("评估类型")
    private String assessmentTypeDesc;
    
    /**
     * 原始得分
     */
    @ExcelProperty("原始得分")
    private Integer rawScore;
    
    /**
     * 风险分数
     */
    @ExcelProperty("风险分数")
    private Integer riskScore;
    
    /**
     * 风险等级
     */
    @ExcelProperty("风险等级")
    private String riskLevelDesc;
    
    /**
     * 评估结果
     */
    @ExcelProperty("评估结果")
    private String result;
    
    /**
     * 健康建议
     */
    @ExcelProperty("健康建议")
    private String advice;
    
    /**
     * 评估时间
     */
    @ExcelProperty("评估时间")
    private String createdAt;
}