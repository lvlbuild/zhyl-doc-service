package com.cdut.zhyldocservice.mapper;

import com.cdut.zhyldocservice.entity.Account;
import com.cdut.zhyldocservice.vo.AccountVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 账户Mapper接口
 * 提供账户表的数据库操作
 */
@Mapper
public interface AccountMapper {
    
    /**
     * 根据账户ID查询账户
     * @param accountId 账户ID
     * @return 账户信息
     */
    Account selectByAccountId(@Param("accountId") Long accountId);
    
    /**
     * 根据用户ID查询账户
     * @param userId 用户ID
     * @return 账户信息
     */
    Account selectByUserId(@Param("userId") Long userId);
    
    /**
     * 根据账户类型查询账户列表
     * @param type 账户类型
     * @return 账户列表
     */
    List<Account> selectByType(@Param("type") String type);
    
    /**
     * 插入账户
     * @param account 账户信息
     * @return 影响行数
     */
    int insert(Account account);
    
    /**
     * 更新账户信息
     * @param account 账户信息
     * @return 影响行数
     */
    int update(Account account);
    
    /**
     * 更新账户余额
     * @param accountId 账户ID
     * @param amount 变动金额（正数增加，负数减少）
     * @return 影响行数
     */
    int updateBalance(@Param("accountId") Long accountId, @Param("amount") BigDecimal amount);
    
    /**
     * 查询账户余额
     * @param accountId 账户ID
     * @return 余额
     */
    BigDecimal selectBalance(@Param("accountId") Long accountId);
    
    /**
     * 根据账户ID查询账户（关联用户信息）
     * @param accountId 账户ID
     * @return 账户信息（包含用户名）
     */
    AccountVO selectByAccountIdWithRelations(@Param("accountId") Long accountId);
    
    /**
     * 根据用户ID查询账户（关联用户信息）
     * @param userId 用户ID
     * @return 账户信息（包含用户名）
     */
    AccountVO selectByUserIdWithRelations(@Param("userId") Long userId);
    
    /**
     * 根据账户类型查询账户列表（关联用户信息）
     * @param type 账户类型
     * @return 账户列表（包含用户名）
     */
    List<AccountVO> selectByTypeWithRelations(@Param("type") String type);
}