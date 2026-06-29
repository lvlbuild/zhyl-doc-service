package com.cdut.zhyldocservice.service.impl;

import com.cdut.zhyldocservice.dto.ChangePasswordDTO;
import com.cdut.zhyldocservice.dto.ChangePhoneDTO;
import com.cdut.zhyldocservice.dto.DoctorProfileDTO;
import com.cdut.zhyldocservice.dto.TransactionQueryDTO;
import com.cdut.zhyldocservice.entity.Account;
import com.cdut.zhyldocservice.entity.AccountTransaction;
import com.cdut.zhyldocservice.entity.Doctor;
import com.cdut.zhyldocservice.entity.User;
import com.cdut.zhyldocservice.exception.BusinessException;
import com.cdut.zhyldocservice.mapper.*;
import com.cdut.zhyldocservice.service.DoctorService;
import com.cdut.zhyldocservice.util.PasswordUtil;
import com.cdut.zhyldocservice.util.RedisUtil;
import com.cdut.zhyldocservice.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 医生个人中心服务实现类
 * 提供医生个人信息管理、工作台统计等功能
 */
@Slf4j
@Service
public class DoctorServiceImpl implements DoctorService {
    
    @Resource
    private DoctorMapper doctorMapper;
    
    @Resource
    private UserMapper userMapper;
    
    @Resource
    private AccountMapper accountMapper;
    
    @Resource
    private AccountTransactionMapper accountTransactionMapper;
    
    @Resource
    private HealthAlertMapper healthAlertMapper;
    
    @Resource
    private HealthAssessmentMapper healthAssessmentMapper;
    
    @Resource
    private FollowupPlanMapper followupPlanMapper;
    
    @Resource
    private FollowupRecordMapper followupRecordMapper;
    
    @Resource
    private PasswordUtil passwordUtil;
    
    @Resource
    private RedisUtil redisUtil;
    
    @Value("${doctor.sms.code.prefix:SMS_CODE:}")
    private String smsCodePrefix;
    
    @Override
    public DoctorProfileVO getDoctorProfile(Long doctorId) {
        // 查询医生信息
        Doctor doctor = doctorMapper.selectByDoctorId(doctorId);
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }
        
        return convertToProfileVO(doctor);
    }
    
    @Override
    public DoctorProfileVO getDoctorProfileByUserId(Long userId) {
        // 查询医生信息
        Doctor doctor = doctorMapper.selectByUserId(userId);
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }
        
        return convertToProfileVO(doctor);
    }
    
    @Override
    @Transactional
    public boolean updateDoctorProfile(DoctorProfileDTO profileDTO) {
        // 检查医生是否存在
        Doctor doctor = doctorMapper.selectByDoctorId(profileDTO.getDoctorId());
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }
        
        // 更新医生信息
        Doctor updateDoctor = new Doctor();
        updateDoctor.setDoctorId(profileDTO.getDoctorId());
        updateDoctor.setName(profileDTO.getName());
        updateDoctor.setTitle(profileDTO.getTitle());
        updateDoctor.setDepartment(profileDTO.getDepartment());
        updateDoctor.setInstitution(profileDTO.getInstitution());
        
        int rows = doctorMapper.update(updateDoctor);
        if (rows <= 0) {
            throw new BusinessException("更新医生信息失败");
        }
        
        log.info("医生信息更新成功: doctorId={}", profileDTO.getDoctorId());
        return true;
    }
    
    @Override
    @Transactional
    public boolean changePassword(ChangePasswordDTO passwordDTO) {
        // 检查两次密码是否一致
        if (!passwordDTO.getNewPassword().equals(passwordDTO.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }
        
        // 查询用户信息
        User user = userMapper.selectByUserId(passwordDTO.getUserId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 验证原密码
        if (!passwordUtil.matches(passwordDTO.getOldPassword(), user.getPasswordHash())) {
            throw new BusinessException("原密码不正确");
        }
        
        // 加密新密码并更新
        String newPasswordHash = passwordUtil.encode(passwordDTO.getNewPassword());
        int rows = userMapper.updatePassword(passwordDTO.getUserId(), newPasswordHash);
        if (rows <= 0) {
            throw new BusinessException("修改密码失败");
        }
        
        log.info("密码修改成功: userId={}", passwordDTO.getUserId());
        return true;
    }
    
    @Override
    @Transactional
    public boolean changePhone(ChangePhoneDTO phoneDTO) {
        // 验证短信验证码
        String cacheCode = (String) redisUtil.get(smsCodePrefix + phoneDTO.getNewPhone());
        if (cacheCode == null || !cacheCode.equals(phoneDTO.getSmsCode())) {
            throw new BusinessException("验证码错误或已过期");
        }
        
        // 查询用户信息
        User user = userMapper.selectByUserId(phoneDTO.getUserId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 检查新手机号是否已被使用
        User existUser = userMapper.selectByPhone(phoneDTO.getNewPhone());
        if (existUser != null) {
            throw new BusinessException("该手机号已被其他用户绑定");
        }
        
        // 更新手机号
        user.setUserId(phoneDTO.getUserId());
        user.setPhone(phoneDTO.getNewPhone());
        int rows = userMapper.update(user);
        if (rows <= 0) {
            throw new BusinessException("更换手机号失败");
        }
        
        // 删除已使用的验证码
        redisUtil.delete(smsCodePrefix + phoneDTO.getNewPhone());
        
        log.info("手机号更换成功: userId={}, newPhone={}", phoneDTO.getUserId(), phoneDTO.getNewPhone());
        return true;
    }
    
    @Override
    public DoctorDashboardVO getDoctorDashboard(Long doctorId) {
        // 检查医生是否存在
        Doctor doctor = doctorMapper.selectByDoctorId(doctorId);
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }
        
        DoctorDashboardVO dashboard = new DoctorDashboardVO();
        
        // 统计负责老人总数
        int elderCount = doctorMapper.countEldersByDoctorId(doctorId);
        dashboard.setElderCount(elderCount);
        
        // 统计今日随访数量
        LocalDateTime todayStart = LocalDateTime.now().with(LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.now().with(LocalTime.MAX);
        int todayFollowupCount = doctorMapper.countTodayFollowups(doctorId, todayStart, todayEnd);
        dashboard.setTodayFollowupCount(todayFollowupCount);
        
        // 统计待处理预警数量
        int unhandledAlertCount = healthAlertMapper.countUnhandledByDoctorId(doctorId);
        dashboard.setUnhandledAlertCount(unhandledAlertCount);
        
        // 统计本月评估数量
        YearMonth currentMonth = YearMonth.now();
        LocalDateTime monthStart = currentMonth.atDay(1).atStartOfDay();
        LocalDateTime monthEnd = currentMonth.atEndOfMonth().atTime(LocalTime.MAX);
        int monthlyAssessmentCount = healthAssessmentMapper.countMonthlyByDoctorId(doctorId, monthStart, monthEnd);
        dashboard.setMonthlyAssessmentCount(monthlyAssessmentCount);
        
        // 统计进行中的随访计划数量
        int activePlanCount = followupPlanMapper.countActiveByDoctorId(doctorId);
        dashboard.setActivePlanCount(activePlanCount);
        
        // 待随访任务数量（进行中的计划数量）
        dashboard.setPendingFollowupCount(activePlanCount);
        
        return dashboard;
    }
    
    @Override
    public PageResult<AccountTransactionVO> getDoctorTransactionPage(Long doctorId, TransactionQueryDTO queryDTO) {
        // 查询医生对应的账户
        Doctor doctor = doctorMapper.selectByDoctorId(doctorId);
        if (doctor == null) {
            throw new BusinessException("医生不存在");
        }
        
        Account account = accountMapper.selectByUserId(doctor.getUserId());
        if (account == null) {
            throw new BusinessException("医生账户不存在");
        }
        
        // 设置账户ID
        queryDTO.setAccountId(account.getAccountId());
        
        // 计算偏移量
        int offset = (queryDTO.getPageNum() - 1) * queryDTO.getPageSize();
        
        // 查询总数
        long total = accountTransactionMapper.countByCondition(
                queryDTO.getAccountId(), queryDTO.getTxType(),
                queryDTO.getStartTime(), queryDTO.getEndTime());
        
        // 查询列表
        List<AccountTransaction> transactions = accountTransactionMapper.selectByCondition(
                queryDTO.getAccountId(), queryDTO.getTxType(),
                queryDTO.getStartTime(), queryDTO.getEndTime(),
                offset, queryDTO.getPageSize());
        
        // 转换为VO
        List<AccountTransactionVO> voList = transactions.stream()
                .map(this::convertToTransactionVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(total, queryDTO.getPageNum(), queryDTO.getPageSize(), voList);
    }
    
    /**
     * 将医生实体转换为个人信息VO
     * @param doctor 医生实体
     * @return 医生个人信息VO
     */
    private DoctorProfileVO convertToProfileVO(Doctor doctor) {
        DoctorProfileVO vo = new DoctorProfileVO();
        BeanUtils.copyProperties(doctor, vo);
        
        // 查询用户信息
        User user = userMapper.selectByUserId(doctor.getUserId());
        if (user != null) {
            vo.setUserId(user.getUserId());
            vo.setUsername(user.getUsername());
            vo.setPhone(user.getPhone());
            vo.setStatus(user.getStatus());
            vo.setStatusDesc(user.getStatus() == 1 ? "正常" : "禁用");
            vo.setCreatedAt(user.getCreatedAt());
        }
        
        return vo;
    }
    
    /**
     * 将流水实体转换为VO
     * @param transaction 流水实体
     * @return 流水VO
     */
    private AccountTransactionVO convertToTransactionVO(AccountTransaction transaction) {
        AccountTransactionVO vo = new AccountTransactionVO();
        BeanUtils.copyProperties(transaction, vo);
        
        // 设置交易类型描述
        vo.setTxTypeDesc(getTxTypeDesc(transaction.getTxType()));
        
        return vo;
    }
    
    /**
     * 获取交易类型描述
     * @param txType 交易类型
     * @return 类型描述
     */
    private String getTxTypeDesc(String txType) {
        if (txType == null) {
            return "未知";
        }
        switch (txType) {
            case "RECHARGE": return "充值";
            case "CONSUME": return "消费";
            case "REFUND": return "退款";
            default: return txType;
        }
    }
}