package com.cdut.zhyldocservice.service.impl;

import com.cdut.zhyldocservice.dto.FollowupPlanDTO;
import com.cdut.zhyldocservice.dto.FollowupQueryDTO;
import com.cdut.zhyldocservice.dto.FollowupRecordDTO;
import com.cdut.zhyldocservice.entity.Doctor;
import com.cdut.zhyldocservice.entity.Elder;
import com.cdut.zhyldocservice.entity.FollowupPlan;
import com.cdut.zhyldocservice.entity.FollowupRecord;
import com.cdut.zhyldocservice.entity.User;
import com.cdut.zhyldocservice.exception.BusinessException;
import com.cdut.zhyldocservice.mapper.DoctorMapper;
import com.cdut.zhyldocservice.mapper.ElderMapper;
import com.cdut.zhyldocservice.mapper.FollowupPlanMapper;
import com.cdut.zhyldocservice.mapper.FollowupRecordMapper;
import com.cdut.zhyldocservice.mapper.UserMapper;
import com.cdut.zhyldocservice.service.FollowupService;
import com.cdut.zhyldocservice.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 随访管理服务实现类
 * 提供随访计划和随访记录的增删改查功能
 */
@Slf4j
@Service
public class FollowupServiceImpl implements FollowupService {
    
    @Resource
    private FollowupPlanMapper followupPlanMapper;
    
    @Resource
    private FollowupRecordMapper followupRecordMapper;
    
    @Resource
    private ElderMapper elderMapper;
    
    @Resource
    private DoctorMapper doctorMapper;
    
    @Resource
    private UserMapper userMapper;
    
    // ==================== 随访计划相关 ====================
    
    @Override
    @Transactional
    public Long createPlan(FollowupPlanDTO planDTO) {
        // 参数校验
        if (planDTO.getStartDate().isAfter(planDTO.getEndDate())) {
            throw new BusinessException("开始日期不能晚于结束日期");
        }
        
        // 检查老人是否存在
        Elder elder = elderMapper.selectByElderId(planDTO.getElderId());
        if (elder == null) {
            throw new BusinessException("老人不存在");
        }
        
        // 检查医生是否存在
        Doctor doctor = doctorMapper.selectByDoctorId(planDTO.getDoctorId());
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }
        
        // 创建随访计划
        FollowupPlan plan = new FollowupPlan();
        BeanUtils.copyProperties(planDTO, plan);
        plan.setStatus("ACTIVE"); // 默认状态为进行中
        
        int rows = followupPlanMapper.insert(plan);
        if (rows <= 0) {
            throw new BusinessException("创建随访计划失败");
        }
        
        log.info("创建随访计划成功: planId={}, elderId={}, doctorId={}", plan.getPlanId(), plan.getElderId(), plan.getDoctorId());
        return plan.getPlanId();
    }
    
    @Override
    @Transactional
    public boolean updatePlan(FollowupPlanDTO planDTO) {
        // 检查计划是否存在
        FollowupPlan existingPlan = followupPlanMapper.selectByPlanId(planDTO.getPlanId());
        if (existingPlan == null) {
            throw new BusinessException("随访计划不存在");
        }
        
        // 更新计划
        FollowupPlan plan = new FollowupPlan();
        BeanUtils.copyProperties(planDTO, plan);
        
        int rows = followupPlanMapper.update(plan);
        if (rows <= 0) {
            throw new BusinessException("更新随访计划失败");
        }
        
        log.info("更新随访计划成功: planId={}", plan.getPlanId());
        return true;
    }
    
    @Override
    public FollowupPlanVO getPlanDetail(Long planId) {
        FollowupPlan plan = followupPlanMapper.selectByPlanId(planId);
        if (plan == null) {
            throw new BusinessException("随访计划不存在");
        }
        
        return convertToPlanVO(plan);
    }
    
    @Override
    public PageResult<FollowupPlanVO> getPlanPage(FollowupQueryDTO queryDTO) {
        // 计算偏移量
        int offset = (queryDTO.getPageNum() - 1) * queryDTO.getPageSize();
        
        // 查询总数
        long total = followupPlanMapper.countByCondition(queryDTO.getElderId(), queryDTO.getDoctorId(), queryDTO.getPlanStatus());
        
        // 查询列表
        List<FollowupPlan> plans = followupPlanMapper.selectByCondition(
                queryDTO.getElderId(), queryDTO.getDoctorId(), queryDTO.getPlanStatus(),
                offset, queryDTO.getPageSize());
        
        // 转换为VO
        List<FollowupPlanVO> voList = plans.stream()
                .map(this::convertToPlanVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(total, queryDTO.getPageNum(), queryDTO.getPageSize(), voList);
    }
    
    @Override
    @Transactional
    public boolean finishPlan(Long planId) {
        FollowupPlan plan = followupPlanMapper.selectByPlanId(planId);
        if (plan == null) {
            throw new BusinessException("随访计划不存在");
        }
        
        if (!"ACTIVE".equals(plan.getStatus())) {
            throw new BusinessException("只有进行中的计划才能完成");
        }
        
        plan.setStatus("FINISHED");
        int rows = followupPlanMapper.update(plan);
        if (rows <= 0) {
            throw new BusinessException("完成随访计划失败");
        }
        
        log.info("完成随访计划成功: planId={}", planId);
        return true;
    }
    
    @Override
    @Transactional
    public boolean cancelPlan(Long planId) {
        FollowupPlan plan = followupPlanMapper.selectByPlanId(planId);
        if (plan == null) {
            throw new BusinessException("随访计划不存在");
        }
        
        if ("FINISHED".equals(plan.getStatus())) {
            throw new BusinessException("已完成的计划不能取消");
        }
        
        plan.setStatus("CANCELLED");
        int rows = followupPlanMapper.update(plan);
        if (rows <= 0) {
            throw new BusinessException("取消随访计划失败");
        }
        
        log.info("取消随访计划成功: planId={}", planId);
        return true;
    }
    
    @Override
    @Transactional
    public boolean deletePlan(Long planId) {
        FollowupPlan plan = followupPlanMapper.selectByPlanId(planId);
        if (plan == null) {
            throw new BusinessException("随访计划不存在");
        }
        
        // 检查是否有关联的随访记录
        List<FollowupRecord> records = followupRecordMapper.selectByPlanId(planId);
        if (records != null && !records.isEmpty()) {
            throw new BusinessException("该计划下存在随访记录，无法删除");
        }
        
        int rows = followupPlanMapper.delete(planId);
        if (rows <= 0) {
            throw new BusinessException("删除随访计划失败");
        }
        
        log.info("删除随访计划成功: planId={}", planId);
        return true;
    }
    
    // ==================== 随访记录相关 ====================
    
    @Override
    @Transactional
    public Long createRecord(FollowupRecordDTO recordDTO) {
        // 检查计划是否存在
        FollowupPlan plan = followupPlanMapper.selectByPlanId(recordDTO.getPlanId());
        if (plan == null) {
            throw new BusinessException("随访计划不存在");
        }
        
        if (!"ACTIVE".equals(plan.getStatus())) {
            throw new BusinessException("该计划已结束或取消，无法添加记录");
        }
        
        // 检查老人是否存在
        Elder elder = elderMapper.selectByElderId(recordDTO.getElderId());
        if (elder == null) {
            throw new BusinessException("老人不存在");
        }
        
        // 检查医生是否存在
        Doctor doctor = doctorMapper.selectByDoctorId(recordDTO.getDoctorId());
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }
        
        // 创建随访记录
        FollowupRecord record = new FollowupRecord();
        BeanUtils.copyProperties(recordDTO, record);
        
        // 如果没有指定随访时间，使用当前时间
        if (record.getFollowupTime() == null) {
            record.setFollowupTime(LocalDateTime.now());
        }
        
        int rows = followupRecordMapper.insert(record);
        if (rows <= 0) {
            throw new BusinessException("创建随访记录失败");
        }
        
        log.info("创建随访记录成功: recordId={}, planId={}", record.getRecordId(), record.getPlanId());
        return record.getRecordId();
    }
    
    @Override
    @Transactional
    public boolean updateRecord(FollowupRecordDTO recordDTO) {
        // 检查记录是否存在
        FollowupRecord existingRecord = followupRecordMapper.selectByRecordId(recordDTO.getRecordId());
        if (existingRecord == null) {
            throw new BusinessException("随访记录不存在");
        }
        
        // 更新记录
        FollowupRecord record = new FollowupRecord();
        BeanUtils.copyProperties(recordDTO, record);
        
        int rows = followupRecordMapper.update(record);
        if (rows <= 0) {
            throw new BusinessException("更新随访记录失败");
        }
        
        log.info("更新随访记录成功: recordId={}", record.getRecordId());
        return true;
    }
    
    @Override
    public FollowupRecordVO getRecordDetail(Long recordId) {
        FollowupRecord record = followupRecordMapper.selectByRecordId(recordId);
        if (record == null) {
            throw new BusinessException("随访记录不存在");
        }
        
        return convertToRecordVO(record);
    }
    
    @Override
    public PageResult<FollowupRecordVO> getRecordPage(FollowupQueryDTO queryDTO) {
        // 计算偏移量
        int offset = (queryDTO.getPageNum() - 1) * queryDTO.getPageSize();
        
        // 查询总数
        long total = followupRecordMapper.countByCondition(
                queryDTO.getElderId(), queryDTO.getDoctorId(), queryDTO.getPlanId(),
                queryDTO.getStartTime(), queryDTO.getEndTime());
        
        // 查询列表
        List<FollowupRecord> records = followupRecordMapper.selectByCondition(
                queryDTO.getElderId(), queryDTO.getDoctorId(), queryDTO.getPlanId(),
                queryDTO.getStartTime(), queryDTO.getEndTime(),
                offset, queryDTO.getPageSize());
        
        // 转换为VO
        List<FollowupRecordVO> voList = records.stream()
                .map(this::convertToRecordVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(total, queryDTO.getPageNum(), queryDTO.getPageSize(), voList);
    }
    
    @Override
    public List<FollowupRecordVO> getRecordsByPlanId(Long planId) {
        List<FollowupRecord> records = followupRecordMapper.selectByPlanId(planId);
        return records.stream()
                .map(this::convertToRecordVO)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional
    public boolean deleteRecord(Long recordId) {
        FollowupRecord record = followupRecordMapper.selectByRecordId(recordId);
        if (record == null) {
            throw new BusinessException("随访记录不存在");
        }
        
        int rows = followupRecordMapper.delete(recordId);
        if (rows <= 0) {
            throw new BusinessException("删除随访记录失败");
        }
        
        log.info("删除随访记录成功: recordId={}", recordId);
        return true;
    }
    
    // ==================== 自动提醒相关 ====================
    
    @Override
    public List<FollowupReminderVO> getExpiringPlanReminders(Long doctorId) {
        // 计算日期范围：今天到3天后
        LocalDate today = LocalDate.now();
        LocalDate threeDaysLater = today.plusDays(3);
        
        // 查询即将到期的计划
        List<FollowupPlan> expiringPlans = followupPlanMapper.selectExpiringPlans(today, threeDaysLater);
        
        // 如果指定了医生ID，过滤该医生的计划
        if (doctorId != null) {
            expiringPlans = expiringPlans.stream()
                    .filter(plan -> doctorId.equals(plan.getDoctorId()))
                    .collect(Collectors.toList());
        }
        
        // 转换为提醒VO
        List<FollowupReminderVO> reminders = new ArrayList<>();
        for (FollowupPlan plan : expiringPlans) {
            FollowupReminderVO reminder = convertToReminderVO(plan);
            reminders.add(reminder);
        }
        
        return reminders;
    }
    
    // ==================== 统计相关 ====================
    
    @Override
    public FollowupStatisticsVO getStatistics(Long doctorId) {
        FollowupStatisticsVO statistics = new FollowupStatisticsVO();
        
        // 统计各状态计划数量
        List<Map<String, Object>> statusCounts = followupPlanMapper.countByStatus(doctorId);
        int totalPlanCount = 0;
        int activePlanCount = 0;
        int finishedPlanCount = 0;
        int cancelledPlanCount = 0;
        
        for (Map<String, Object> statusCount : statusCounts) {
            String status = (String) statusCount.get("status");
            Integer count = ((Number) statusCount.get("count")).intValue();
            totalPlanCount += count;
            
            switch (status) {
                case "ACTIVE":
                    activePlanCount = count;
                    break;
                case "FINISHED":
                    finishedPlanCount = count;
                    break;
                case "CANCELLED":
                    cancelledPlanCount = count;
                    break;
            }
        }
        
        statistics.setTotalPlanCount(totalPlanCount);
        statistics.setActivePlanCount(activePlanCount);
        statistics.setFinishedPlanCount(finishedPlanCount);
        statistics.setCancelledPlanCount(cancelledPlanCount);
        
        // 计算完成率
        double completionRate = totalPlanCount > 0 ? (double) finishedPlanCount / totalPlanCount * 100 : 0;
        statistics.setCompletionRate(Math.round(completionRate * 100.0) / 100.0);
        
        // 查询即将到期的计划数
        LocalDate today = LocalDate.now();
        LocalDate threeDaysLater = today.plusDays(3);
        List<FollowupPlan> expiringPlans = followupPlanMapper.selectExpiringPlans(today, threeDaysLater);
        if (doctorId != null) {
            expiringPlans = expiringPlans.stream()
                    .filter(plan -> doctorId.equals(plan.getDoctorId()))
                    .collect(Collectors.toList());
        }
        statistics.setExpiringPlanCount(expiringPlans.size());
        
        // 统计随访方式
        List<Map<String, Object>> methodCounts = followupRecordMapper.countByFollowupType(doctorId, null, null);
        Map<String, Integer> methodStatistics = new HashMap<>();
        for (Map<String, Object> methodCount : methodCounts) {
            String method = (String) methodCount.get("followup_type");
            Integer count = ((Number) methodCount.get("count")).intValue();
            methodStatistics.put(method, count);
        }
        statistics.setMethodStatistics(methodStatistics);
        
        // 统计状态分布
        Map<String, Integer> statusStatistics = new HashMap<>();
        statusStatistics.put("ACTIVE", activePlanCount);
        statusStatistics.put("FINISHED", finishedPlanCount);
        statusStatistics.put("CANCELLED", cancelledPlanCount);
        statistics.setStatusStatistics(statusStatistics);
        
        // 统计随访记录总数
        int totalRecordCount = methodCounts.stream()
                .mapToInt(m -> ((Number) m.get("count")).intValue())
                .sum();
        statistics.setTotalRecordCount(totalRecordCount);
        
        return statistics;
    }
    
    // ==================== 私有方法 ====================
    
    /**
     * 每日扫描随访计划，生成到期提醒
     * @return 生成的提醒数量
     */
    @Override
    public int generateDailyReminders() {
        log.info("开始扫描即将到期的随访计划...");
        
        // 计算日期范围：今天到3天后
        LocalDate today = LocalDate.now();
        LocalDate threeDaysLater = today.plusDays(3);
        
        // 查询即将到期的计划
        List<FollowupPlan> expiringPlans = followupPlanMapper.selectExpiringPlans(today, threeDaysLater);
        
        if (expiringPlans == null || expiringPlans.isEmpty()) {
            log.info("没有即将到期的随访计划");
            return 0;
        }
        
        // 生成提醒记录
        int reminderCount = 0;
        for (FollowupPlan plan : expiringPlans) {
            try {
                // 转换为提醒VO并记录日志
                FollowupReminderVO reminder = convertToReminderVO(plan);
                log.info("生成随访提醒: planId={}, elderName={}, daysUntilExpiry={}, message={}", 
                        plan.getPlanId(), reminder.getElderName(), reminder.getDaysUntilExpiry(), reminder.getReminderMessage());
                reminderCount++;
            } catch (Exception e) {
                log.error("生成随访提醒失败: planId={}, error={}", plan.getPlanId(), e.getMessage());
            }
        }
        
        log.info("随访计划扫描完成，共生成 {} 条提醒", reminderCount);
        return reminderCount;
    }
    
    /**
     * 将随访计划实体转换为VO
     * @param plan 随访计划实体
     * @return 随访计划VO
     */
    private FollowupPlanVO convertToPlanVO(FollowupPlan plan) {
        FollowupPlanVO vo = new FollowupPlanVO();
        BeanUtils.copyProperties(plan, vo);
        
        // 设置老人姓名
        Elder elder = elderMapper.selectByElderId(plan.getElderId());
        if (elder != null) {
            vo.setElderName(elder.getName());
        }
        
        // 设置医生姓名
        Doctor doctor = doctorMapper.selectByDoctorId(plan.getDoctorId());
        if (doctor != null) {
            vo.setDoctorName(doctor.getName());
        }
        
        // 设置状态描述
        vo.setStatusDesc(getStatusDesc(plan.getStatus()));
        
        // 查询已完成的随访次数
        List<FollowupRecord> records = followupRecordMapper.selectByPlanId(plan.getPlanId());
        vo.setCompletedCount(records != null ? records.size() : 0);
        
        // 判断是否即将到期（3天内）
        LocalDate today = LocalDate.now();
        long daysUntilExpiry = ChronoUnit.DAYS.between(today, plan.getEndDate());
        vo.setExpiringSoon(daysUntilExpiry >= 0 && daysUntilExpiry <= 3);
        
        return vo;
    }
    
    /**
     * 将随访记录实体转换为VO
     * @param record 随访记录实体
     * @return 随访记录VO
     */
    private FollowupRecordVO convertToRecordVO(FollowupRecord record) {
        FollowupRecordVO vo = new FollowupRecordVO();
        BeanUtils.copyProperties(record, vo);
        
        // 设置计划类型
        FollowupPlan plan = followupPlanMapper.selectByPlanId(record.getPlanId());
        if (plan != null) {
            vo.setPlanType(plan.getPlanType());
        }
        
        // 设置老人姓名
        Elder elder = elderMapper.selectByElderId(record.getElderId());
        if (elder != null) {
            vo.setElderName(elder.getName());
        }
        
        // 设置医生姓名
        Doctor doctor = doctorMapper.selectByDoctorId(record.getDoctorId());
        if (doctor != null) {
            vo.setDoctorName(doctor.getName());
        }
        
        // 解析随访方式（从内容中提取）
        vo.setFollowupMethod(extractFollowupMethod(record.getContent()));
        
        return vo;
    }
    
    /**
     * 将随访计划转换为提醒VO
     * @param plan 随访计划实体
     * @return 提醒VO
     */
    private FollowupReminderVO convertToReminderVO(FollowupPlan plan) {
        FollowupReminderVO reminder = new FollowupReminderVO();
        reminder.setPlanId(plan.getPlanId());
        reminder.setElderId(plan.getElderId());
        reminder.setPlanType(plan.getPlanType());
        reminder.setFrequency(plan.getFrequency());
        reminder.setEndDate(plan.getEndDate().toString());
        
        // 设置老人信息
        Elder elder = elderMapper.selectByElderId(plan.getElderId());
        if (elder != null) {
            reminder.setElderName(elder.getName());
            // 获取老人手机号
            User user = userMapper.selectByUserId(elder.getUserId());
            if (user != null) {
                reminder.setElderPhone(user.getPhone());
            }
        }
        
        // 计算距离到期天数
        LocalDate today = LocalDate.now();
        long daysUntilExpiry = ChronoUnit.DAYS.between(today, plan.getEndDate());
        reminder.setDaysUntilExpiry((int) daysUntilExpiry);
        
        // 设置提醒消息
        if (daysUntilExpiry == 0) {
            reminder.setReminderMessage("今天是随访计划到期日，请及时处理");
        } else if (daysUntilExpiry == 1) {
            reminder.setReminderMessage("明天是随访计划到期日，请做好准备");
        } else if (daysUntilExpiry == 2) {
            reminder.setReminderMessage("后天是随访计划到期日，请提前安排");
        } else {
            reminder.setReminderMessage("随访计划将在" + daysUntilExpiry + "天后到期");
        }
        
        return reminder;
    }
    
    /**
     * 获取状态描述
     * @param status 状态码
     * @return 状态描述
     */
    private String getStatusDesc(String status) {
        switch (status) {
            case "ACTIVE":
                return "进行中";
            case "FINISHED":
                return "已完成";
            case "CANCELLED":
                return "已取消";
            default:
                return status;
        }
    }
    
    /**
     * 从随访内容中提取随访方式
     * @param content 随访内容
     * @return 随访方式
     */
    private String extractFollowupMethod(String content) {
        if (content == null) {
            return "其他";
        }
        
        if (content.contains("上门")) {
            return "上门随访";
        } else if (content.contains("电话")) {
            return "电话随访";
        } else if (content.contains("门诊")) {
            return "门诊随访";
        } else if (content.contains("视频")) {
            return "视频随访";
        } else {
            return "其他";
        }
    }
}