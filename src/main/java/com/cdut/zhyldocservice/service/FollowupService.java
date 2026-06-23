package com.cdut.zhyldocservice.service;

import com.cdut.zhyldocservice.dto.FollowupPlanDTO;
import com.cdut.zhyldocservice.dto.FollowupQueryDTO;
import com.cdut.zhyldocservice.dto.FollowupRecordDTO;
import com.cdut.zhyldocservice.vo.*;

import java.util.List;

/**
 * 随访管理服务接口
 * 提供随访计划和随访记录管理功能
 */
public interface FollowupService {
    
    // ==================== 随访计划相关 ====================
    
    /**
     * 创建随访计划
     * @param planDTO 随访计划参数
     * @return 计划ID
     */
    Long createPlan(FollowupPlanDTO planDTO);
    
    /**
     * 更新随访计划
     * @param planDTO 随访计划参数
     * @return 是否成功
     */
    boolean updatePlan(FollowupPlanDTO planDTO);
    
    /**
     * 查询随访计划详情
     * @param planId 计划ID
     * @return 随访计划信息
     */
    FollowupPlanVO getPlanDetail(Long planId);
    
    /**
     * 分页查询随访计划列表
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    PageResult<FollowupPlanVO> getPlanPage(FollowupQueryDTO queryDTO);
    
    /**
     * 完成随访计划
     * @param planId 计划ID
     * @return 是否成功
     */
    boolean finishPlan(Long planId);
    
    /**
     * 取消随访计划
     * @param planId 计划ID
     * @return 是否成功
     */
    boolean cancelPlan(Long planId);
    
    /**
     * 删除随访计划
     * @param planId 计划ID
     * @return 是否成功
     */
    boolean deletePlan(Long planId);
    
    // ==================== 随访记录相关 ====================
    
    /**
     * 创建随访记录
     * @param recordDTO 随访记录参数
     * @return 记录ID
     */
    Long createRecord(FollowupRecordDTO recordDTO);
    
    /**
     * 更新随访记录
     * @param recordDTO 随访记录参数
     * @return 是否成功
     */
    boolean updateRecord(FollowupRecordDTO recordDTO);
    
    /**
     * 查询随访记录详情
     * @param recordId 记录ID
     * @return 随访记录信息
     */
    FollowupRecordVO getRecordDetail(Long recordId);
    
    /**
     * 分页查询随访记录列表
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    PageResult<FollowupRecordVO> getRecordPage(FollowupQueryDTO queryDTO);
    
    /**
     * 根据计划ID查询随访记录列表
     * @param planId 计划ID
     * @return 随访记录列表
     */
    List<FollowupRecordVO> getRecordsByPlanId(Long planId);
    
    /**
     * 删除随访记录
     * @param recordId 记录ID
     * @return 是否成功
     */
    boolean deleteRecord(Long recordId);
    
    // ==================== 自动提醒相关 ====================
    
    /**
     * 获取即将到期的随访计划提醒（3天内）
     * @param doctorId 医生ID（可选）
     * @return 提醒列表
     */
    List<FollowupReminderVO> getExpiringPlanReminders(Long doctorId);
    
    // ==================== 统计相关 ====================
    
    /**
     * 获取随访统计信息
     * @param doctorId 医生ID（可选）
     * @return 统计信息
     */
    FollowupStatisticsVO getStatistics(Long doctorId);
    
    // ==================== 定时任务相关 ====================
    
    /**
     * 每日扫描随访计划，生成到期提醒
     * @return 生成的提醒数量
     */
    int generateDailyReminders();
}