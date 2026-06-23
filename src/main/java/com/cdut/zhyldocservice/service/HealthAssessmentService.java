package com.cdut.zhyldocservice.service;

import com.cdut.zhyldocservice.dto.AssessmentQueryDTO;
import com.cdut.zhyldocservice.dto.HealthAssessmentDTO;
import com.cdut.zhyldocservice.vo.*;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 健康评估服务接口
 * 提供健康评估管理功能
 */
public interface HealthAssessmentService {
    
    /**
     * 创建健康评估
     * 系统自动计算风险分数，生成评估结论与健康建议
     * @param assessmentDTO 评估参数
     * @return 评估ID
     */
    Long createAssessment(HealthAssessmentDTO assessmentDTO);
    
    /**
     * 更新健康评估
     * @param assessmentDTO 评估参数
     * @return 是否成功
     */
    boolean updateAssessment(HealthAssessmentDTO assessmentDTO);
    
    /**
     * 查询评估详情
     * @param assessmentId 评估ID
     * @return 评估信息
     */
    HealthAssessmentVO getAssessmentDetail(Long assessmentId);
    
    /**
     * 分页查询评估列表
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    PageResult<HealthAssessmentVO> getAssessmentPage(AssessmentQueryDTO queryDTO);
    
    /**
     * 查询老人历史评估时间线
     * @param elderId 老人ID
     * @return 评估列表（按时间倒序）
     */
    List<HealthAssessmentVO> getAssessmentTimeline(Long elderId);
    
    /**
     * 查询老人指定类型的评估历史
     * @param elderId 老人ID
     * @param assessmentType 评估类型
     * @return 评估列表
     */
    List<HealthAssessmentVO> getAssessmentsByType(Long elderId, String assessmentType);
    
    /**
     * 删除评估记录
     * @param assessmentId 评估ID
     * @return 是否成功
     */
    boolean deleteAssessment(Long assessmentId);
    
    /**
     * 获取评估统计信息
     * @param elderId 老人ID（可选）
     * @param doctorId 医生ID（可选）
     * @return 统计信息
     */
    AssessmentStatisticsVO getStatistics(Long elderId, Long doctorId);
    
    /**
     * 导出评估报告Excel
     * @param queryDTO 查询参数
     * @param response HTTP响应
     */
    void exportAssessmentReport(AssessmentQueryDTO queryDTO, HttpServletResponse response);
}