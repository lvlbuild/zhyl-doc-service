package com.cdut.zhyldocservice.controller;

import com.cdut.zhyldocservice.dto.ElderDTO;
import com.cdut.zhyldocservice.dto.ElderQueryDTO;
import com.cdut.zhyldocservice.dto.HealthRecordDTO;
import com.cdut.zhyldocservice.service.ElderService;
import com.cdut.zhyldocservice.util.ExcelUtil;
import com.cdut.zhyldocservice.util.Result;
import com.cdut.zhyldocservice.vo.ElderExcelVO;
import com.cdut.zhyldocservice.vo.ElderVO;
import com.cdut.zhyldocservice.vo.HealthRecordVO;
import com.cdut.zhyldocservice.vo.PageResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;

import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 老人档案控制器
 * 处理老人档案和健康档案相关请求
 */
@Slf4j
@RestController
@RequestMapping("/elder")
public class ElderController {
    
    @Resource
    private ElderService elderService;
    
    /**
     * 新增老人档案
     * @param elderDTO 老人档案参数
     * @return 老人ID
     */
    @PostMapping("/add")
    public Result<Long> addElder(@Valid @RequestBody ElderDTO elderDTO) {
        Long elderId = elderService.addElder(elderDTO);
        return Result.success(elderId);
    }
    
    /**
     * 编辑老人档案
     * @param elderDTO 老人档案参数
     * @return 是否成功
     */
    @PutMapping("/update")
    public Result<Boolean> updateElder(@Valid @RequestBody ElderDTO elderDTO) {
        boolean result = elderService.updateElder(elderDTO);
        return Result.success(result);
    }
    
    /**
     * 查询老人档案详情
     * @param elderId 老人ID
     * @return 老人档案信息
     */
    @GetMapping("/detail/{elderId}")
    public Result<ElderVO> getElderDetail(@PathVariable Long elderId) {
        ElderVO elderVO = elderService.getElderDetail(elderId);
        return Result.success(elderVO);
    }
    
    /**
     * 分页查询老人列表
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<PageResult<ElderVO>> getElderPage(ElderQueryDTO queryDTO) {
        PageResult<ElderVO> pageResult = elderService.getElderPage(queryDTO);
        return Result.success(pageResult);
    }
    
    /**
     * 导出老人列表Excel
     * @param queryDTO 查询参数
     * @param response HTTP响应
     */
    @GetMapping("/export")
    public void exportElderList(ElderQueryDTO queryDTO, HttpServletResponse response) {
        // 查询老人列表
        List<ElderVO> list = elderService.exportElderList(queryDTO);
        
        // 转换为Excel导出VO
        List<ElderExcelVO> excelList = list.stream().map(elderVO -> {
            ElderExcelVO excelVO = new ElderExcelVO();
            BeanUtils.copyProperties(elderVO, excelVO);
            // 格式化出生日期
            if (elderVO.getBirthDate() != null) {
                excelVO.setBirthDate(elderVO.getBirthDate().toString());
            }
            return excelVO;
        }).collect(Collectors.toList());
        
        // 导出Excel
        ExcelUtil.export(response, "老人档案列表", "老人档案", ElderExcelVO.class, excelList);
    }
    
    /**
     * 新增健康档案
     * @param healthRecordDTO 健康档案参数
     * @return 档案ID
     */
    @PostMapping("/health-record/add")
    public Result<Long> addHealthRecord(@Valid @RequestBody HealthRecordDTO healthRecordDTO) {
        Long recordId = elderService.addHealthRecord(healthRecordDTO);
        return Result.success(recordId);
    }
    
    /**
     * 编辑健康档案
     * @param healthRecordDTO 健康档案参数
     * @return 是否成功
     */
    @PutMapping("/health-record/update")
    public Result<Boolean> updateHealthRecord(@Valid @RequestBody HealthRecordDTO healthRecordDTO) {
        boolean result = elderService.updateHealthRecord(healthRecordDTO);
        return Result.success(result);
    }
    
    /**
     * 查询健康档案详情
     * @param recordId 档案ID
     * @return 健康档案信息
     */
    @GetMapping("/health-record/detail/{recordId}")
    public Result<HealthRecordVO> getHealthRecordDetail(@PathVariable Long recordId) {
        HealthRecordVO healthRecordVO = elderService.getHealthRecordDetail(recordId);
        return Result.success(healthRecordVO);
    }
    
    /**
     * 查询老人健康档案列表（时间轴）
     * @param elderId 老人ID
     * @return 健康档案列表
     */
    @GetMapping("/health-record/timeline/{elderId}")
    public Result<List<HealthRecordVO>> getHealthRecordTimeline(@PathVariable Long elderId) {
        List<HealthRecordVO> list = elderService.getHealthRecordTimeline(elderId);
        return Result.success(list);
    }
    
    /**
     * 更新老人风险等级
     * @param elderId 老人ID
     * @param riskLevel 风险等级
     * @return 是否成功
     */
    @PutMapping("/risk-level/{elderId}")
    public Result<Boolean> updateRiskLevel(@PathVariable Long elderId, @RequestParam String riskLevel) {
        boolean result = elderService.updateRiskLevel(elderId, riskLevel);
        return Result.success(result);
    }
    
    /**
     * 更新老人紧急联系人
     * @param elderId 老人ID
     * @param emergencyContact 紧急联系人
     * @return 是否成功
     */
    @PutMapping("/emergency-contact/{elderId}")
    public Result<Boolean> updateEmergencyContact(@PathVariable Long elderId, @RequestParam String emergencyContact) {
        boolean result = elderService.updateEmergencyContact(elderId, emergencyContact);
        return Result.success(result);
    }
}