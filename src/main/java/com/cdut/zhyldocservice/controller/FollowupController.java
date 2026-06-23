package com.cdut.zhyldocservice.controller;

import com.cdut.zhyldocservice.dto.FollowupPlanDTO;
import com.cdut.zhyldocservice.dto.FollowupQueryDTO;
import com.cdut.zhyldocservice.dto.FollowupRecordDTO;
import com.cdut.zhyldocservice.service.FollowupService;
import com.cdut.zhyldocservice.util.Result;
import com.cdut.zhyldocservice.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;

/**
 * 随访管理控制器
 * 处理随访计划和随访记录相关请求
 */
@Slf4j
@RestController
@RequestMapping("/followup")
public class FollowupController {
    
    @Resource
    private FollowupService followupService;
    
    // ==================== 随访计划相关接口 ====================
    
    /**
     * 创建随访计划
     * @param planDTO 随访计划参数
     * @return 计划ID
     */
    @PostMapping("/plan/add")
    public Result<Long> addPlan(@Valid @RequestBody FollowupPlanDTO planDTO) {
        Long planId = followupService.createPlan(planDTO);
        return Result.success(planId, "创建随访计划成功");
    }
    
    /**
     * 更新随访计划
     * @param planDTO 随访计划参数
     * @return 是否成功
     */
    @PutMapping("/plan/update")
    public Result<Boolean> updatePlan(@Valid @RequestBody FollowupPlanDTO planDTO) {
        boolean success = followupService.updatePlan(planDTO);
        return Result.success(success, "更新随访计划成功");
    }
    
    /**
     * 查询随访计划详情
     * @param planId 计划ID
     * @return 随访计划信息
     */
    @GetMapping("/plan/detail/{planId}")
    public Result<FollowupPlanVO> getPlanDetail(@PathVariable Long planId) {
        FollowupPlanVO planVO = followupService.getPlanDetail(planId);
        return Result.success(planVO);
    }
    
    /**
     * 分页查询随访计划列表
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    @GetMapping("/plan/page")
    public Result<PageResult<FollowupPlanVO>> getPlanPage(FollowupQueryDTO queryDTO) {
        PageResult<FollowupPlanVO> pageResult = followupService.getPlanPage(queryDTO);
        return Result.success(pageResult);
    }
    
    /**
     * 完成随访计划
     * @param planId 计划ID
     * @return 是否成功
     */
    @PutMapping("/plan/finish/{planId}")
    public Result<Boolean> finishPlan(@PathVariable Long planId) {
        boolean success = followupService.finishPlan(planId);
        return Result.success(success, "完成随访计划成功");
    }
    
    /**
     * 取消随访计划
     * @param planId 计划ID
     * @return 是否成功
     */
    @PutMapping("/plan/cancel/{planId}")
    public Result<Boolean> cancelPlan(@PathVariable Long planId) {
        boolean success = followupService.cancelPlan(planId);
        return Result.success(success, "取消随访计划成功");
    }
    
    /**
     * 删除随访计划
     * @param planId 计划ID
     * @return 是否成功
     */
    @DeleteMapping("/plan/delete/{planId}")
    public Result<Boolean> deletePlan(@PathVariable Long planId) {
        boolean success = followupService.deletePlan(planId);
        return Result.success(success, "删除随访计划成功");
    }
    
    // ==================== 随访记录相关接口 ====================
    
    /**
     * 创建随访记录
     * @param recordDTO 随访记录参数
     * @return 记录ID
     */
    @PostMapping("/record/add")
    public Result<Long> addRecord(@Valid @RequestBody FollowupRecordDTO recordDTO) {
        Long recordId = followupService.createRecord(recordDTO);
        return Result.success(recordId, "创建随访记录成功");
    }
    
    /**
     * 更新随访记录
     * @param recordDTO 随访记录参数
     * @return 是否成功
     */
    @PutMapping("/record/update")
    public Result<Boolean> updateRecord(@Valid @RequestBody FollowupRecordDTO recordDTO) {
        boolean success = followupService.updateRecord(recordDTO);
        return Result.success(success, "更新随访记录成功");
    }
    
    /**
     * 查询随访记录详情
     * @param recordId 记录ID
     * @return 随访记录信息
     */
    @GetMapping("/record/detail/{recordId}")
    public Result<FollowupRecordVO> getRecordDetail(@PathVariable Long recordId) {
        FollowupRecordVO recordVO = followupService.getRecordDetail(recordId);
        return Result.success(recordVO);
    }
    
    /**
     * 分页查询随访记录列表
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    @GetMapping("/record/page")
    public Result<PageResult<FollowupRecordVO>> getRecordPage(FollowupQueryDTO queryDTO) {
        PageResult<FollowupRecordVO> pageResult = followupService.getRecordPage(queryDTO);
        return Result.success(pageResult);
    }
    
    /**
     * 根据计划ID查询随访记录列表
     * @param planId 计划ID
     * @return 随访记录列表
     */
    @GetMapping("/record/list/{planId}")
    public Result<List<FollowupRecordVO>> getRecordsByPlanId(@PathVariable Long planId) {
        List<FollowupRecordVO> records = followupService.getRecordsByPlanId(planId);
        return Result.success(records);
    }
    
    /**
     * 删除随访记录
     * @param recordId 记录ID
     * @return 是否成功
     */
    @DeleteMapping("/record/delete/{recordId}")
    public Result<Boolean> deleteRecord(@PathVariable Long recordId) {
        boolean success = followupService.deleteRecord(recordId);
        return Result.success(success, "删除随访记录成功");
    }
    
    // ==================== 自动提醒相关接口 ====================
    
    /**
     * 获取即将到期的随访计划提醒（3天内）
     * @param doctorId 医生ID（可选）
     * @return 提醒列表
     */
    @GetMapping("/reminder")
    public Result<List<FollowupReminderVO>> getExpiringPlanReminders(
            @RequestParam(required = false) Long doctorId) {
        List<FollowupReminderVO> reminders = followupService.getExpiringPlanReminders(doctorId);
        return Result.success(reminders);
    }
    
    // ==================== 统计相关接口 ====================
    
    /**
     * 获取随访统计信息
     * @param doctorId 医生ID（可选）
     * @return 统计信息
     */
    @GetMapping("/statistics")
    public Result<FollowupStatisticsVO> getStatistics(
            @RequestParam(required = false) Long doctorId) {
        FollowupStatisticsVO statistics = followupService.getStatistics(doctorId);
        return Result.success(statistics);
    }
}