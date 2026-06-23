package com.cdut.zhyldocservice.service;

import com.cdut.zhyldocservice.dto.AccountTransactionDTO;
import com.cdut.zhyldocservice.dto.ElderServiceStatusDTO;
import com.cdut.zhyldocservice.dto.TransactionQueryDTO;
import com.cdut.zhyldocservice.vo.*;

import java.math.BigDecimal;

/**
 * 账户管理服务接口
 * 提供老人账户和流水管理功能
 */
public interface AccountService {
    
    /**
     * 查询账户信息
     * @param accountId 账户ID
     * @return 账户信息
     */
    AccountVO getAccountInfo(Long accountId);
    
    /**
     * 根据用户ID查询账户信息
     * @param userId 用户ID
     * @return 账户信息
     */
    AccountVO getAccountByUserId(Long userId);
    
    /**
     * 查询账户余额
     * @param accountId 账户ID
     * @return 余额
     */
    BigDecimal getBalance(Long accountId);
    
    /**
     * 充值
     * @param transactionDTO 交易参数
     * @return 流水ID
     */
    Long recharge(AccountTransactionDTO transactionDTO);
    
    /**
     * 消费
     * @param transactionDTO 交易参数
     * @return 流水ID
     */
    Long consume(AccountTransactionDTO transactionDTO);
    
    /**
     * 退款
     * @param transactionDTO 交易参数
     * @return 流水ID
     */
    Long refund(AccountTransactionDTO transactionDTO);
    
    /**
     * 分页查询收支明细
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    PageResult<AccountTransactionVO> getTransactionPage(TransactionQueryDTO queryDTO);
    
    /**
     * 查询账户统计信息
     * @param accountId 账户ID
     * @return 统计信息
     */
    AccountStatisticsVO getAccountStatistics(Long accountId);
    
    /**
     * 查询老人绑定的全部服务记录
     * @param elderId 老人ID
     * @return 服务记录汇总
     */
    ElderServiceSummaryVO getElderServiceSummary(Long elderId);
    
    /**
     * 分配责任医生
     * @param statusDTO 服务状态参数
     * @return 是否成功
     */
    boolean assignDoctor(ElderServiceStatusDTO statusDTO);
    
    /**
     * 标记老人服务状态
     * @param statusDTO 服务状态参数
     * @return 是否成功
     */
    boolean updateServiceStatus(ElderServiceStatusDTO statusDTO);
}