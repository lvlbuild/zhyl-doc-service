package com.cdut.zhyldocservice.mapper;

import com.cdut.zhyldocservice.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 用户Mapper接口
 * 提供用户表的数据库操作
 */
@Mapper
public interface UserMapper {
    
    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户信息
     */
    User selectByUsername(@Param("username") String username);
    
    /**
     * 根据手机号查询用户
     * @param phone 手机号
     * @return 用户信息
     */
    User selectByPhone(@Param("phone") String phone);
    
    /**
     * 根据用户ID查询用户
     * @param userId 用户ID
     * @return 用户信息
     */
    User selectByUserId(@Param("userId") Long userId);
    
    /**
     * 插入新用户
     * @param user 用户信息
     * @return 影响行数
     */
    int insert(User user);
    
    /**
     * 更新用户信息
     * @param user 用户信息
     * @return 影响行数
     */
    int update(User user);
    
    /**
     * 更新用户密码
     * @param userId 用户ID
     * @param passwordHash 新密码哈希值
     * @return 影响行数
     */
    int updatePassword(@Param("userId") Long userId, @Param("passwordHash") String passwordHash);
    
    /**
     * 检查用户名是否已存在
     * @param username 用户名
     * @return 存在的数量（0表示不存在）
     */
    int countByUsername(@Param("username") String username);
    
    /**
     * 更新用户头像
     * @param userId 用户ID
     * @param avatar 头像URL
     * @return 影响行数
     */
    int updateAvatar(@Param("userId") Long userId, @Param("avatar") String avatar);
}
