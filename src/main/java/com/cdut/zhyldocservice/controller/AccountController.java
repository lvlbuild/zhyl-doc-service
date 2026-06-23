package com.cdut.zhyldocservice.controller;

import com.cdut.zhyldocservice.dto.AccountTransactionDTO;
import com.cdut.zhyldocservice.dto.ElderServiceStatusDTO;
import com.cdut.zhyldocservice.dto.TransactionQueryDTO;
import com.cdut.zhyldocservice.service.AccountService;
import com.cdut.zhyldocservice.util.Result;
import com.cdut.zhyldocservice.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.math.BigDecimal;

/**
 * 账户管理控制器
 * 处理老人账户和流水相关请求
 */
@Slf4j
@RestController
@RequestMapping("/account")
public class AccountController {
    
    @Resource
    private AccountService accountService;
    
    /**
     * 查询账户信息
     * @param accountId 账户ID
     * @return 账户信息
     */
    @GetMapping("/detail/{accountId}")
    public Result<AccountVO> getAccountInfo(@PathVariable Long accountId) {
        AccountVO vo = accountService.getAccountInfo(accountId);
        return Result.success(vo);
    }
    
    /**
     * 根据用户ID查询账户信息
     * @param userId 用户ID
     * @return 账户信息
     */
    @GetMapping("/user/{userId}")
    public Result<AccountVO> getAccountByUserId(@PathVariable Long userId) {
        AccountVO vo = accountService.getAccountByUserId(userId);
        return Result.success(vo);
    }
    
    /**
     * 查询账户余额
     * @param accountId 账户ID
     * @return 余额
     */
    @GetMapping("/balance/{accountId}")
    public Result<BigDecimal> getBalance(@PathVariable Long accountId) {
        BigDecimal balance = accountService.getBalance(accountId);
        return Result.success(balance);
    }
    
    /**
     * 充值
     * @param transactionDTO 交易参数
     * @return 流水ID
     */
    @PostMapping("/recharge")
    public Result<Long> recharge(@Valid @RequestBody AccountTransactionDTO transactionDTO) {
        Long txId = accountService.recharge(transactionDTO);
        return Result.success(txId, "充值成功");
    }
    
    /**
     * 消费
     * @param transactionDTO 交易参数
     * @return 流水ID
     */
    @PostMapping("/consume")
    public Result<Long> consume(@Valid @RequestBody AccountTransactionDTO transactionDTO) {
        Long txId = accountService.consume(transactionDTO);
        return Result.success(txId, "消费成功");
    }
    
    /**
     * 退款
     * @param transactionDTO 交易参数
     * @return 流水ID
     */
    @PostMapping("/refund")
    public Result<Long> refund(@Valid @RequestBody AccountTransactionDTO transactionDTO) {
        Long txId = accountService.refund(transactionDTO);
        return Result.success(txId, "退款成功");
    }
    
    /**
     * 分页查询收支明细
     * @param queryDTO 查询参数
     * @return 分页结果
     */
    @GetMapping("/transaction/page")
    public Result<PageResult<AccountTransactionVO>> getTransactionPage(TransactionQueryDTO queryDTO) {
        PageResult<AccountTransactionVO> pageResult = accountService.getTransactionPage(queryDTO);
        return Result.success(pageResult);
    }
    
    /**
     * 查询账户统计信息
     * @param accountId 账户ID
     * @return 统计信息
     */
    @GetMapping("/statistics/{accountId}")
    public Result<AccountStatisticsVO> getAccountStatistics(@PathVariable Long accountId) {
        AccountStatisticsVO statistics = accountService.getAccountStatistics(accountId);
        return Result.success(statistics);
    }
    
    /**
     * 查询老人绑定的全部服务记录
     * @param elderId 老人ID
     * @return 服务记录汇总
     */
    @GetMapping("/elder/service-summary/{elderId}")
    public Result<ElderServiceSummaryVO> getElderServiceSummary(@PathVariable Long elderId) {
        ElderServiceSummaryVO summary = accountService.getElderServiceSummary(elderId);
        return Result.success(summary);
    }
    
    /**
     * 分配责任医生
     * @param statusDTO 服务状态参数
     * @return 是否成功
     */
    @PostMapping("/assign-doctor")
    public Result<Boolean> assignDoctor(@Valid @RequestBody ElderServiceStatusDTO statusDTO) {
        boolean success = accountService.assignDoctor(statusDTO);
        return Result.success(success, "分配责任医生成功");
    }
    
    /**
     * 标记老人服务状态
     * @param statusDTO 服务状态参数
     * @return 是否成功
     */
    @PostMapping("/update-service-status")
    public Result<Boolean> updateServiceStatus(@Valid @RequestBody ElderServiceStatusDTO statusDTO) {
        boolean success = accountService.updateServiceStatus(statusDTO);
        return Result.success(success, "更新服务状态成功");
    }
}