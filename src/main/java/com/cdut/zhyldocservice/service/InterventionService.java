package com.cdut.zhyldocservice.service;

import com.cdut.zhyldocservice.dto.InterventionQueryDTO;
import com.cdut.zhyldocservice.dto.InterventionRecordDTO;
import com.cdut.zhyldocservice.vo.InterventionRecordVO;
import com.cdut.zhyldocservice.vo.InterventionStatisticsVO;
import com.cdut.zhyldocservice.vo.PageResult;

import java.util.List;

/**
 * 干预记录服务接口
 * 提供干预记录管理功能
 */
public interface InterventionService {
    
    /**
     * 创建干预记录
     * @param recordDTO 干预记录参数
     * @return 干预ID
     */
    Long createIntervention(InterventionRecordDTO recordDTO);
    
    /**
     * 更新干预记录
     * @param recordDTO 干预记录参数
     * @return 是否成功
     */
    boolean updateIntervention(InterventionRecordDTO recordDTO);
    
    /**
     * 查询干预记录详情
     * @param interventionId 干预ID
     * @return 干预记录信息
     */
    InterventionRecordVO getInterventionDetail(Long interventionId);
    
    /**
     * 分页查询干预记录列表
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    PageResult<InterventionRecordVO> getInterventionPage(InterventionQueryDTO queryDTO);
    
    /**
     * 根据老人ID查询全部历史干预记录
     * @param elderId 老人ID
     * @return 干预记录列表
     */
    List<InterventionRecordVO> getInterventionsByElderId(Long elderId);
    
    /**
     * 根据随访记录ID查询干预记录列表
     * @param recordId 随访记录ID
     * @return 干预记录列表
     */
    List<InterventionRecordVO> getInterventionsByRecordId(Long recordId);
    
    /**
     * 删除干预记录
     * @param interventionId 干预ID
     * @return 是否成功
     */
    boolean deleteIntervention(Long interventionId);
    
    /**
     * 获取干预统计信息
     * @param elderId 老人ID（可选）
     * @param doctorId 医生ID（可选）
     * @return 统计信息
     */
    InterventionStatisticsVO getStatistics(Long elderId, Long doctorId);
}