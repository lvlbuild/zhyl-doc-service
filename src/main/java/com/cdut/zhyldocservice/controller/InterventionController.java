package com.cdut.zhyldocservice.controller;

import com.cdut.zhyldocservice.dto.InterventionQueryDTO;
import com.cdut.zhyldocservice.dto.InterventionRecordDTO;
import com.cdut.zhyldocservice.service.InterventionService;
import com.cdut.zhyldocservice.util.Result;
import com.cdut.zhyldocservice.vo.InterventionRecordVO;
import com.cdut.zhyldocservice.vo.InterventionStatisticsVO;
import com.cdut.zhyldocservice.vo.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;

/**
 * 干预记录控制器
 * 处理干预记录相关请求
 */
@Slf4j
@RestController
@RequestMapping("/intervention")
public class InterventionController {
    
    @Resource
    private InterventionService interventionService;
    
    /**
     * 创建干预记录
     * @param recordDTO 干预记录参数
     * @return 干预ID
     */
    @PostMapping("/add")
    public Result<Long> addIntervention(@Valid @RequestBody InterventionRecordDTO recordDTO) {
        Long interventionId = interventionService.createIntervention(recordDTO);
        return Result.success(interventionId, "创建干预记录成功");
    }
    
    /**
     * 更新干预记录
     * @param recordDTO 干预记录参数
     * @return 是否成功
     */
    @PutMapping("/update")
    public Result<Boolean> updateIntervention(@Valid @RequestBody InterventionRecordDTO recordDTO) {
        boolean success = interventionService.updateIntervention(recordDTO);
        return Result.success(success, "更新干预记录成功");
    }
    
    /**
     * 查询干预记录详情
     * @param interventionId 干预ID
     * @return 干预记录信息
     */
    @GetMapping("/detail/{interventionId}")
    public Result<InterventionRecordVO> getInterventionDetail(@PathVariable Long interventionId) {
        InterventionRecordVO vo = interventionService.getInterventionDetail(interventionId);
        return Result.success(vo);
    }
    
    /**
     * 分页查询干预记录列表
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<PageResult<InterventionRecordVO>> getInterventionPage(InterventionQueryDTO queryDTO) {
        PageResult<InterventionRecordVO> pageResult = interventionService.getInterventionPage(queryDTO);
        return Result.success(pageResult);
    }
    
    /**
     * 根据老人ID查询全部历史干预记录
     * @param elderId 老人ID
     * @return 干预记录列表
     */
    @GetMapping("/list/elder/{elderId}")
    public Result<List<InterventionRecordVO>> getInterventionsByElderId(@PathVariable Long elderId) {
        List<InterventionRecordVO> list = interventionService.getInterventionsByElderId(elderId);
        return Result.success(list);
    }
    
    /**
     * 根据随访记录ID查询干预记录列表
     * @param recordId 随访记录ID
     * @return 干预记录列表
     */
    @GetMapping("/list/record/{recordId}")
    public Result<List<InterventionRecordVO>> getInterventionsByRecordId(@PathVariable Long recordId) {
        List<InterventionRecordVO> list = interventionService.getInterventionsByRecordId(recordId);
        return Result.success(list);
    }
    
    /**
     * 删除干预记录
     * @param interventionId 干预ID
     * @return 是否成功
     */
    @DeleteMapping("/delete/{interventionId}")
    public Result<Boolean> deleteIntervention(@PathVariable Long interventionId) {
        boolean success = interventionService.deleteIntervention(interventionId);
        return Result.success(success, "删除干预记录成功");
    }
    
    /**
     * 获取干预统计信息
     * @param elderId 老人ID（可选）
     * @param doctorId 医生ID（可选）
     * @return 统计信息
     */
    @GetMapping("/statistics")
    public Result<InterventionStatisticsVO> getStatistics(
            @RequestParam(required = false) Long elderId,
            @RequestParam(required = false) Long doctorId) {
        InterventionStatisticsVO statistics = interventionService.getStatistics(elderId, doctorId);
        return Result.success(statistics);
    }
}