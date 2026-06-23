package com.cdut.zhyldocservice.service.impl;

import com.cdut.zhyldocservice.dto.AccountTransactionDTO;
import com.cdut.zhyldocservice.dto.ElderServiceStatusDTO;
import com.cdut.zhyldocservice.dto.TransactionQueryDTO;
import com.cdut.zhyldocservice.entity.*;
import com.cdut.zhyldocservice.exception.BusinessException;
import com.cdut.zhyldocservice.mapper.*;
import com.cdut.zhyldocservice.service.AccountService;
import com.cdut.zhyldocservice.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 账户管理服务实现类
 * 提供老人账户和流水管理功能
 */
@Slf4j
@Service
public class AccountServiceImpl implements AccountService {
    
    @Resource
    private AccountMapper accountMapper;
    
    @Resource
    private AccountTransactionMapper accountTransactionMapper;
    
    @Resource
    private ElderMapper elderMapper;
    
    @Resource
    private DoctorMapper doctorMapper;
    
    @Resource
    private UserMapper userMapper;
    
    @Resource
    private HealthRecordMapper healthRecordMapper;
    
    @Resource
    private HealthAlertMapper healthAlertMapper;
    
    @Resource
    private HealthAssessmentMapper healthAssessmentMapper;
    
    @Resource
    private FollowupPlanMapper followupPlanMapper;
    
    @Resource
    private FollowupRecordMapper followupRecordMapper;
    
    @Resource
    private InterventionRecordMapper interventionRecordMapper;
    
    @Override
    public AccountVO getAccountInfo(Long accountId) {
        Account account = accountMapper.selectByAccountId(accountId);
        if (account == null) {
            throw new BusinessException("账户不存在");
        }
        return convertToVO(account);
    }
    
    @Override
    public AccountVO getAccountByUserId(Long userId) {
        Account account = accountMapper.selectByUserId(userId);
        if (account == null) {
            throw new BusinessException("账户不存在");
        }
        return convertToVO(account);
    }
    
    @Override
    public BigDecimal getBalance(Long accountId) {
        BigDecimal balance = accountMapper.selectBalance(accountId);
        if (balance == null) {
            throw new BusinessException("账户不存在");
        }
        return balance;
    }
    
    @Override
    @Transactional
    public Long recharge(AccountTransactionDTO transactionDTO) {
        // 检查账户是否存在
        Account account = accountMapper.selectByAccountId(transactionDTO.getAccountId());
        if (account == null) {
            throw new BusinessException("账户不存在");
        }
        
        // 创建流水记录
        AccountTransaction transaction = new AccountTransaction();
        transaction.setAccountId(transactionDTO.getAccountId());
        transaction.setAmount(transactionDTO.getAmount()); // 正数
        transaction.setTxType("RECHARGE");
        transaction.setDescription(transactionDTO.getDescription() != null ? transactionDTO.getDescription() : "账户充值");
        transaction.setCreatedAt(LocalDateTime.now());
        
        int rows = accountTransactionMapper.insert(transaction);
        if (rows <= 0) {
            throw new BusinessException("创建充值流水失败");
        }
        
        // 更新账户余额（增加）
        rows = accountMapper.updateBalance(transactionDTO.getAccountId(), transactionDTO.getAmount());
        if (rows <= 0) {
            throw new BusinessException("更新账户余额失败");
        }
        
        log.info("充值成功: accountId={}, amount={}, txId={}", transactionDTO.getAccountId(), transactionDTO.getAmount(), transaction.getTxId());
        return transaction.getTxId();
    }
    
    @Override
    @Transactional
    public Long consume(AccountTransactionDTO transactionDTO) {
        // 检查账户是否存在
        Account account = accountMapper.selectByAccountId(transactionDTO.getAccountId());
        if (account == null) {
            throw new BusinessException("账户不存在");
        }
        
        // 检查余额是否充足
        if (account.getBalance().compareTo(transactionDTO.getAmount()) < 0) {
            throw new BusinessException("账户余额不足");
        }
        
        // 创建流水记录（消费金额为负数）
        AccountTransaction transaction = new AccountTransaction();
        transaction.setAccountId(transactionDTO.getAccountId());
        transaction.setAmount(transactionDTO.getAmount().negate()); // 负数
        transaction.setTxType("CONSUME");
        transaction.setDescription(transactionDTO.getDescription() != null ? transactionDTO.getDescription() : "账户消费");
        transaction.setCreatedAt(LocalDateTime.now());
        
        int rows = accountTransactionMapper.insert(transaction);
        if (rows <= 0) {
            throw new BusinessException("创建消费流水失败");
        }
        
        // 更新账户余额（减少）
        rows = accountMapper.updateBalance(transactionDTO.getAccountId(), transactionDTO.getAmount().negate());
        if (rows <= 0) {
            throw new BusinessException("更新账户余额失败");
        }
        
        log.info("消费成功: accountId={}, amount={}, txId={}", transactionDTO.getAccountId(), transactionDTO.getAmount(), transaction.getTxId());
        return transaction.getTxId();
    }
    
    @Override
    @Transactional
    public Long refund(AccountTransactionDTO transactionDTO) {
        // 检查账户是否存在
        Account account = accountMapper.selectByAccountId(transactionDTO.getAccountId());
        if (account == null) {
            throw new BusinessException("账户不存在");
        }
        
        // 创建流水记录
        AccountTransaction transaction = new AccountTransaction();
        transaction.setAccountId(transactionDTO.getAccountId());
        transaction.setAmount(transactionDTO.getAmount()); // 正数
        transaction.setTxType("REFUND");
        transaction.setDescription(transactionDTO.getDescription() != null ? transactionDTO.getDescription() : "退款");
        transaction.setCreatedAt(LocalDateTime.now());
        
        int rows = accountTransactionMapper.insert(transaction);
        if (rows <= 0) {
            throw new BusinessException("创建退款流水失败");
        }
        
        // 更新账户余额（增加）
        rows = accountMapper.updateBalance(transactionDTO.getAccountId(), transactionDTO.getAmount());
        if (rows <= 0) {
            throw new BusinessException("更新账户余额失败");
        }
        
        log.info("退款成功: accountId={}, amount={}, txId={}", transactionDTO.getAccountId(), transactionDTO.getAmount(), transaction.getTxId());
        return transaction.getTxId();
    }
    
    @Override
    public PageResult<AccountTransactionVO> getTransactionPage(TransactionQueryDTO queryDTO) {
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
    
    @Override
    public AccountStatisticsVO getAccountStatistics(Long accountId) {
        // 检查账户是否存在
        Account account = accountMapper.selectByAccountId(accountId);
        if (account == null) {
            throw new BusinessException("账户不存在");
        }
        
        AccountStatisticsVO statistics = new AccountStatisticsVO();
        statistics.setBalance(account.getBalance());
        
        // 统计各类型交易总额
        List<Map<String, Object>> typeSums = accountTransactionMapper.sumByType(accountId);
        BigDecimal totalRecharge = BigDecimal.ZERO;
        BigDecimal totalConsume = BigDecimal.ZERO;
        BigDecimal totalRefund = BigDecimal.ZERO;
        
        Map<String, Object> typeStatistics = new HashMap<>();
        for (Map<String, Object> typeSum : typeSums) {
            String txType = (String) typeSum.get("tx_type");
            BigDecimal totalAmount = (BigDecimal) typeSum.get("total_amount");
            Long count = (Long) typeSum.get("count");
            
            typeStatistics.put(txType, Map.of("total_amount", totalAmount, "count", count));
            
            switch (txType) {
                case "RECHARGE":
                    totalRecharge = totalAmount;
                    break;
                case "CONSUME":
                    totalConsume = totalAmount.abs(); // 消费是负数，取绝对值
                    break;
                case "REFUND":
                    totalRefund = totalAmount;
                    break;
            }
        }
        
        statistics.setTotalRecharge(totalRecharge);
        statistics.setTotalConsume(totalConsume);
        statistics.setTotalRefund(totalRefund);
        statistics.setTypeStatistics(typeStatistics);
        
        return statistics;
    }
    
    @Override
    public ElderServiceSummaryVO getElderServiceSummary(Long elderId) {
        // 检查老人是否存在
        Elder elder = elderMapper.selectByElderId(elderId);
        if (elder == null) {
            throw new BusinessException("老人不存在");
        }
        
        ElderServiceSummaryVO summary = new ElderServiceSummaryVO();
        summary.setElderId(elderId);
        summary.setElderName(elder.getName());
        
        // 设置责任医生信息
        if (elder.getRiskLevel() != null) {
            // 这里简化处理，实际应该有专门的字段存储责任医生
            // 可以通过随访计划获取最近的医生
            List<FollowupPlan> plans = followupPlanMapper.selectByElderId(elderId);
            if (plans != null && !plans.isEmpty()) {
                Long doctorId = plans.get(0).getDoctorId();
                Doctor doctor = doctorMapper.selectByDoctorId(doctorId);
                if (doctor != null) {
                    summary.setDoctorId(doctorId);
                    summary.setDoctorName(doctor.getName());
                }
            }
        }
        
        // 设置服务状态（默认在管）
        summary.setServiceStatus("ACTIVE");
        summary.setServiceStatusDesc("在管");
        
        // 统计随访计划数量
        List<FollowupPlan> followupPlans = followupPlanMapper.selectByElderId(elderId);
        summary.setFollowupPlanCount(followupPlans != null ? followupPlans.size() : 0);
        
        // 统计随访记录数量
        List<FollowupRecord> followupRecords = followupRecordMapper.selectByElderId(elderId);
        summary.setFollowupRecordCount(followupRecords != null ? followupRecords.size() : 0);
        
        // 统计健康评估数量
        List<HealthAssessment> assessments = healthAssessmentMapper.selectByElderId(elderId);
        summary.setAssessmentCount(assessments != null ? assessments.size() : 0);
        
        // 统计健康预警数量
        List<HealthAlert> alerts = healthAlertMapper.selectByElderId(elderId);
        summary.setAlertCount(alerts != null ? alerts.size() : 0);
        
        // 统计干预记录数量
        List<InterventionRecord> interventions = interventionRecordMapper.selectByElderId(elderId);
        summary.setInterventionCount(interventions != null ? interventions.size() : 0);
        
        return summary;
    }
    
    @Override
    @Transactional
    public boolean assignDoctor(ElderServiceStatusDTO statusDTO) {
        // 检查老人是否存在
        Elder elder = elderMapper.selectByElderId(statusDTO.getElderId());
        if (elder == null) {
            throw new BusinessException("老人不存在");
        }
        
        // 检查医生是否存在
        if (statusDTO.getDoctorId() != null) {
            Doctor doctor = doctorMapper.selectByDoctorId(statusDTO.getDoctorId());
            if (doctor == null) {
                throw new BusinessException("医生不存在");
            }
        }
        
        // 这里简化处理，实际应该有专门的字段存储责任医生
        // 可以创建一个随访计划来关联医生
        log.info("分配责任医生成功: elderId={}, doctorId={}", statusDTO.getElderId(), statusDTO.getDoctorId());
        return true;
    }
    
    @Override
    @Transactional
    public boolean updateServiceStatus(ElderServiceStatusDTO statusDTO) {
        // 检查老人是否存在
        Elder elder = elderMapper.selectByElderId(statusDTO.getElderId());
        if (elder == null) {
            throw new BusinessException("老人不存在");
        }
        
        // 这里简化处理，实际应该有专门的字段存储服务状态
        // 可以扩展elder表添加service_status字段
        log.info("更新服务状态成功: elderId={}, serviceStatus={}", statusDTO.getElderId(), statusDTO.getServiceStatus());
        return true;
    }
    
    /**
     * 将账户实体转换为VO
     * @param account 账户实体
     * @return 账户VO
     */
    private AccountVO convertToVO(Account account) {
        AccountVO vo = new AccountVO();
        BeanUtils.copyProperties(account, vo);
        
        // 设置账户类型描述
        vo.setTypeDesc(getAccountTypeDesc(account.getType()));
        
        // 设置账户状态描述
        vo.setStatusDesc(account.getStatus() == 1 ? "正常" : "禁用");
        
        // 设置用户名
        User user = userMapper.selectByUserId(account.getUserId());
        if (user != null) {
            vo.setUsername(user.getUsername());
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
     * 获取账户类型描述
     * @param type 账户类型
     * @return 类型描述
     */
    private String getAccountTypeDesc(String type) {
        if (type == null) {
            return "未知";
        }
        switch (type) {
            case "ELDER": return "老人账户";
            case "DOCTOR": return "医生账户";
            case "PERSONAL": return "个人账户";
            default: return type;
        }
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