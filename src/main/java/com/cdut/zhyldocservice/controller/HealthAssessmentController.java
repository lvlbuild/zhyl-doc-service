package com.cdut.zhyldocservice.controller;

import com.cdut.zhyldocservice.dto.AssessmentQueryDTO;
import com.cdut.zhyldocservice.dto.HealthAssessmentDTO;
import com.cdut.zhyldocservice.service.HealthAssessmentService;
import com.cdut.zhyldocservice.util.Result;
import com.cdut.zhyldocservice.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.List;

/**
 * 健康评估控制器
 * 处理健康评估相关请求
 */
@Slf4j
@RestController
@RequestMapping("/assessment")
public class HealthAssessmentController {
    
    @Resource
    private HealthAssessmentService healthAssessmentService;
    
    /**
     * 创建健康评估
     * 系统自动计算风险分数，生成评估结论与健康建议
     * @param assessmentDTO 评估参数
     * @return 评估ID
     */
    @PostMapping("/add")
    public Result<Long> addAssessment(@Valid @RequestBody HealthAssessmentDTO assessmentDTO) {
        Long assessmentId = healthAssessmentService.createAssessment(assessmentDTO);
        return Result.success(assessmentId, "创建健康评估成功");
    }
    
    /**
     * 更新健康评估
     * @param assessmentDTO 评估参数
     * @return 是否成功
     */
    @PutMapping("/update")
    public Result<Boolean> updateAssessment(@Valid @RequestBody HealthAssessmentDTO assessmentDTO) {
        boolean success = healthAssessmentService.updateAssessment(assessmentDTO);
        return Result.success(success, "更新健康评估成功");
    }
    
    /**
     * 查询评估详情
     * @param assessmentId 评估ID
     * @return 评估信息
     */
    @GetMapping("/detail/{assessmentId}")
    public Result<HealthAssessmentVO> getAssessmentDetail(@PathVariable Long assessmentId) {
        HealthAssessmentVO vo = healthAssessmentService.getAssessmentDetail(assessmentId);
        return Result.success(vo);
    }
    
    /**
     * 分页查询评估列表
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<PageResult<HealthAssessmentVO>> getAssessmentPage(AssessmentQueryDTO queryDTO) {
        PageResult<HealthAssessmentVO> pageResult = healthAssessmentService.getAssessmentPage(queryDTO);
        return Result.success(pageResult);
    }
    
    /**
     * 查询老人历史评估时间线
     * @param elderId 老人ID
     * @return 评估列表
     */
    @GetMapping("/timeline/{elderId}")
    public Result<List<HealthAssessmentVO>> getAssessmentTimeline(@PathVariable Long elderId) {
        List<HealthAssessmentVO> list = healthAssessmentService.getAssessmentTimeline(elderId);
        return Result.success(list);
    }
    
    /**
     * 查询老人指定类型的评估历史
     * @param elderId 老人ID
     * @param assessmentType 评估类型
     * @return 评估列表
     */
    @GetMapping("/list/{elderId}")
    public Result<List<HealthAssessmentVO>> getAssessmentsByType(
            @PathVariable Long elderId,
            @RequestParam String assessmentType) {
        List<HealthAssessmentVO> list = healthAssessmentService.getAssessmentsByType(elderId, assessmentType);
        return Result.success(list);
    }
    
    /**
     * 删除评估记录
     * @param assessmentId 评估ID
     * @return 是否成功
     */
    @DeleteMapping("/delete/{assessmentId}")
    public Result<Boolean> deleteAssessment(@PathVariable Long assessmentId) {
        boolean success = healthAssessmentService.deleteAssessment(assessmentId);
        return Result.success(success, "删除健康评估成功");
    }
    
    /**
     * 获取评估统计信息
     * @param elderId 老人ID（可选）
     * @param doctorId 医生ID（可选）
     * @return 统计信息
     */
    @GetMapping("/statistics")
    public Result<AssessmentStatisticsVO> getStatistics(
            @RequestParam(required = false) Long elderId,
            @RequestParam(required = false) Long doctorId) {
        AssessmentStatisticsVO statistics = healthAssessmentService.getStatistics(elderId, doctorId);
        return Result.success(statistics);
    }
    
    /**
     * 导出评估报告Excel
     * @param queryDTO 查询参数
     * @param response HTTP响应
     */
    @GetMapping("/export")
    public void exportAssessmentReport(AssessmentQueryDTO queryDTO, HttpServletResponse response) {
        healthAssessmentService.exportAssessmentReport(queryDTO, response);
    }
}