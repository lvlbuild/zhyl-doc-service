package com.cdut.zhyldocservice.util;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.Collection;
import java.util.concurrent.TimeUnit;

/**
 * Redis工具类
 * 提供Redis常用操作方法，支持验证码、Token、高频数据缓存
 */
@Component
public class RedisUtil {
    
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    
    // ==================== 验证码相关 ====================
    
    /**
     * 验证码缓存前缀
     */
    private static final String CAPTCHA_PREFIX = "captcha:";
    
    /**
     * 验证码过期时间（5分钟）
     */
    private static final long CAPTCHA_EXPIRE = 5;
    
    // ==================== 登录Token相关 ====================
    
    /**
     * Token缓存前缀
     */
    private static final String TOKEN_PREFIX = "token:";
    
    /**
     * Token过期时间（24小时）
     */
    private static final long TOKEN_EXPIRE = 24;
    
    // ==================== 登录失败次数相关 ====================
    
    /**
     * 登录失败次数缓存前缀
     */
    private static final String LOGIN_FAIL_PREFIX = "login:fail:";
    
    /**
     * 登录失败次数过期时间（30分钟）
     */
    private static final long LOGIN_FAIL_EXPIRE = 30;
    
    /**
     * 最大登录失败次数
     */
    private static final int MAX_LOGIN_FAIL_COUNT = 5;
    
    /**
     * 设置缓存
     * @param key 缓存键
     * @param value 缓存值
     */
    public void set(String key, Object value) {
        ValueOperations<String, Object> operations = redisTemplate.opsForValue();
        operations.set(key, value);
    }
    
    /**
     * 设置缓存（带过期时间）
     * @param key 缓存键
     * @param value 缓存值
     * @param timeout 过期时间
     * @param unit 时间单位
     */
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        ValueOperations<String, Object> operations = redisTemplate.opsForValue();
        operations.set(key, value, timeout, unit);
    }
    
    /**
     * 获取缓存
     * @param key 缓存键
     * @return 缓存值
     */
    public Object get(String key) {
        ValueOperations<String, Object> operations = redisTemplate.opsForValue();
        return operations.get(key);
    }
    
    /**
     * 获取缓存（指定类型）
     * @param key 缓存键
     * @param clazz 类型
     * @return 缓存值
     */
    public <T> T get(String key, Class<T> clazz) {
        ValueOperations<String, Object> operations = redisTemplate.opsForValue();
        Object value = operations.get(key);
        if (value != null && clazz.isInstance(value)) {
            return clazz.cast(value);
        }
        return null;
    }
    
    /**
     * 删除缓存
     * @param key 缓存键
     * @return 是否删除成功
     */
    public boolean delete(String key) {
        return Boolean.TRUE.equals(redisTemplate.delete(key));
    }
    
    /**
     * 判断缓存是否存在
     * @param key 缓存键
     * @return 是否存在
     */
    public boolean hasKey(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
    
    /**
     * 设置过期时间
     * @param key 缓存键
     * @param timeout 过期时间
     * @param unit 时间单位
     * @return 是否设置成功
     */
    public boolean expire(String key, long timeout, TimeUnit unit) {
        return Boolean.TRUE.equals(redisTemplate.expire(key, timeout, unit));
    }
    
    /**
     * 获取过期时间
     * @param key 缓存键
     * @return 过期时间（秒）
     */
    public Long getExpire(String key) {
        return redisTemplate.getExpire(key);
    }
    
    /**
     * 递增
     * @param key 缓存键
     * @param delta 递增因子
     * @return 递增后的值
     */
    public Long increment(String key, long delta) {
        return redisTemplate.opsForValue().increment(key, delta);
    }
    
    /**
     * 批量删除缓存
     * @param keys 缓存键集合
     */
    public void deleteBatch(Collection<String> keys) {
        redisTemplate.delete(keys);
    }
    
    // ==================== 验证码业务方法 ====================
    
    /**
     * 保存验证码
     * @param phone 手机号
     * @param code 验证码
     */
    public void saveCaptcha(String phone, String code) {
        String key = CAPTCHA_PREFIX + phone;
        set(key, code, CAPTCHA_EXPIRE, TimeUnit.MINUTES);
    }
    
    /**
     * 获取验证码
     * @param phone 手机号
     * @return 验证码
     */
    public String getCaptcha(String phone) {
        String key = CAPTCHA_PREFIX + phone;
        return get(key, String.class);
    }
    
    /**
     * 删除验证码
     * @param phone 手机号
     */
    public void deleteCaptcha(String phone) {
        String key = CAPTCHA_PREFIX + phone;
        delete(key);
    }
    
    // ==================== Token业务方法 ====================
    
    /**
     * 保存Token
     * @param userId 用户ID
     * @param token Token
     */
    public void saveToken(Long userId, String token) {
        String key = TOKEN_PREFIX + userId;
        set(key, token, TOKEN_EXPIRE, TimeUnit.HOURS);
    }
    
    /**
     * 获取Token
     * @param userId 用户ID
     * @return Token
     */
    public String getToken(Long userId) {
        String key = TOKEN_PREFIX + userId;
        return get(key, String.class);
    }
    
    /**
     * 删除Token
     * @param userId 用户ID
     */
    public void deleteToken(Long userId) {
        String key = TOKEN_PREFIX + userId;
        delete(key);
    }
    
    /**
     * 刷新Token过期时间
     * @param userId 用户ID
     */
    public void refreshToken(Long userId) {
        String key = TOKEN_PREFIX + userId;
        expire(key, TOKEN_EXPIRE, TimeUnit.HOURS);
    }
    
    // ==================== 登录失败次数业务方法 ====================
    
    /**
     * 增加登录失败次数
     * @param username 用户名
     * @return 当前失败次数
     */
    public Long incrementLoginFailCount(String username) {
        String key = LOGIN_FAIL_PREFIX + username;
        Long count = increment(key, 1);
        // 第一次失败时设置过期时间
        if (count != null && count == 1) {
            expire(key, LOGIN_FAIL_EXPIRE, TimeUnit.MINUTES);
        }
        return count;
    }
    
    /**
     * 获取登录失败次数
     * @param username 用户名
     * @return 失败次数
     */
    public Integer getLoginFailCount(String username) {
        String key = LOGIN_FAIL_PREFIX + username;
        Object value = get(key);
        if (value != null) {
            return Integer.parseInt(value.toString());
        }
        return 0;
    }
    
    /**
     * 清除登录失败次数
     * @param username 用户名
     */
    public void clearLoginFailCount(String username) {
        String key = LOGIN_FAIL_PREFIX + username;
        delete(key);
    }
    
    /**
     * 判断账号是否被锁定
     * @param username 用户名
     * @return 是否被锁定
     */
    public boolean isAccountLocked(String username) {
        Integer count = getLoginFailCount(username);
        return count >= MAX_LOGIN_FAIL_COUNT;
    }
    
    /**
     * 高频数据缓存 - 获取或加载
     * @param key 缓存键
     * @param expireTime 过期时间
     * @param unit 时间单位
     * @param loader 数据加载器
     * @return 缓存数据
     */
    @SuppressWarnings("unchecked")
    public <T> T getOrLoad(String key, long expireTime, TimeUnit unit, java.util.function.Supplier<T> loader) {
        Object value = get(key);
        if (value != null) {
            return (T) value;
        }
        T data = loader.get();
        if (data != null) {
            set(key, data, expireTime, unit);
        }
        return data;
    }
}