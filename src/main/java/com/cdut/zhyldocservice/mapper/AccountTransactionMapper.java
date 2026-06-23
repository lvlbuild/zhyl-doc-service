package com.cdut.zhyldocservice.mapper;

import com.cdut.zhyldocservice.entity.AccountTransaction;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 账户流水Mapper接口
 * 提供账户流水表的数据库操作
 */
@Mapper
public interface AccountTransactionMapper {
    
    /**
     * 根据流水ID查询流水
     * @param txId 流水ID
     * @return 流水信息
     */
    AccountTransaction selectByTxId(@Param("txId") Long txId);
    
    /**
     * 根据账户ID查询流水列表（按时间倒序）
     * @param accountId 账户ID
     * @return 流水列表
     */
    List<AccountTransaction> selectByAccountId(@Param("accountId") Long accountId);
    
    /**
     * 根据条件分页查询流水
     * @param accountId 账户ID
     * @param txType 交易类型（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @param offset 偏移量
     * @param limit 每页数量
     * @return 流水列表
     */
    List<AccountTransaction> selectByCondition(@Param("accountId") Long accountId, 
                                               @Param("txType") String txType,
                                               @Param("startTime") LocalDateTime startTime,
                                               @Param("endTime") LocalDateTime endTime,
                                               @Param("offset") Integer offset, 
                                               @Param("limit") Integer limit);
    
    /**
     * 根据条件查询流水总数
     * @param accountId 账户ID
     * @param txType 交易类型（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 总数
     */
    long countByCondition(@Param("accountId") Long accountId, 
                          @Param("txType") String txType,
                          @Param("startTime") LocalDateTime startTime,
                          @Param("endTime") LocalDateTime endTime);
    
    /**
     * 插入流水记录
     * @param transaction 流水信息
     * @return 影响行数
     */
    int insert(AccountTransaction transaction);
    
    /**
     * 统计各类型交易总额
     * @param accountId 账户ID
     * @return 统计结果
     */
    List<Map<String, Object>> sumByType(@Param("accountId") Long accountId);
}