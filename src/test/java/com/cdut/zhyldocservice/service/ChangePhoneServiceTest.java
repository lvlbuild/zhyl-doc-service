package com.cdut.zhyldocservice.service;

import com.cdut.zhyldocservice.dto.ChangePhoneDTO;
import com.cdut.zhyldocservice.entity.User;
import com.cdut.zhyldocservice.exception.BusinessException;
import com.cdut.zhyldocservice.mapper.UserMapper;
import com.cdut.zhyldocservice.service.impl.DoctorServiceImpl;
import com.cdut.zhyldocservice.util.PasswordUtil;
import com.cdut.zhyldocservice.util.RedisUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 更换手机号功能 - 单元测试类
 *
 * <p><b>【测试目标】</b></p>
 * <p>
 * 针对 {@link DoctorServiceImpl#changePhone(ChangePhoneDTO)} 方法进行全面测试，
 * 覆盖以下场景：
 * <ul>
 *   <li>正常更换手机号（验证码正确、手机号未被占用）</li>
 *   <li>验证码错误或已过期</li>
 *   <li>验证码为null（Redis中不存在）</li>
 *   <li>用户不存在</li>
 *   <li>新手机号已被其他用户绑定</li>
 *   <li>数据库更新失败（影响行数为0）</li>
 * </ul>
 * </p>
 *
 * <p><b>【测试策略】</b></p>
 * <p>
 * 采用 Mockito 模拟所有外部依赖（UserMapper、RedisUtil），
 * 使用 ReflectionTestUtils 注入 {@code @Value} 配置项（smsCodePrefix），
 * 隔离测试 Service 层的业务逻辑。
 * </p>
 *
 * <p><b>【生活化比喻】</b></p>
 * <p>
 * 就像测试银行更换绑定手机号的流程：
 * 先验证短信验证码 → 检查你是不是我们的客户 → 检查新手机号有没有被别人用过 → 执行更换。
 * 我们在实验室里模拟每个环节的正常和异常情况。
 * </p>
 *
 * @author ZHYL Team
 * @since 2026-06-26
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("更换手机号功能测试")
class ChangePhoneServiceTest {

    // ==================== Mock 依赖对象 ====================

    /**
     * 模拟用户 Mapper 接口（数据库操作代理）
     */
    @Mock
    private UserMapper userMapper;

    /**
     * 模拟 Redis 工具类（验证码缓存操作）
     */
    @Mock
    private RedisUtil redisUtil;

    /**
     * 模拟密码工具类（本功能不直接使用，但 DoctorServiceImpl 依赖它）
     */
    @Mock
    private PasswordUtil passwordUtil;

    // ==================== 被测对象 ====================

    @InjectMocks
    private DoctorServiceImpl doctorService;

    // ==================== 测试常量 ====================

    private static final Long TEST_USER_ID = 1L;
    private static final String OLD_PHONE = "13800138000";
    private static final String NEW_PHONE = "13900139000";
    private static final String CORRECT_SMS_CODE = "123456";
    private static final String WRONG_SMS_CODE = "999999";

    /**
     * 测试用的用户对象
     */
    private User testUser;

    // ==================== 初始化 ====================

    /**
     * 每个测试方法执行前的初始化操作
     * <p>
     * 除了构造测试数据外，还需要通过反射设置 {@code @Value} 注入的配置项 smsCodePrefix，
     * 因为 Mockito 不会自动处理 Spring 的 {@code @Value} 注解注入。
     * </p>
     */
    @BeforeEach
    void setUp() {
        // 构造测试用户
        testUser = new User();
        testUser.setUserId(TEST_USER_ID);
        testUser.setUsername("doctor_zhang");
        testUser.setPasswordHash("$2a$10$hashValue");
        testUser.setRole("DOCTOR");
        testUser.setPhone(OLD_PHONE);
        testUser.setStatus(1);

        // 通过反射注入 @Value 配置项
        // 生活化比喻：就像手动给一个设备装上电池——Spring  normally 会自动装，
        // 但在测试环境中 Spring 没有启动，所以我们要手动装。
        ReflectionTestUtils.setField(doctorService, "smsCodePrefix", "SMS_CODE:");
    }

    // ==================== 正常场景测试 ====================

    /**
     * 测试用例：正常更换手机号成功
     *
     * <p><b>【完整流程】</b></p>
     * <ol>
     *   <li>Redis 中验证码正确</li>
     *   <li>用户存在</li>
     *   <li>新手机号未被占用</li>
     *   <li>数据库更新成功</li>
     *   <li>Redis 中验证码被删除</li>
     * </ol>
     */
    @Test
    @DisplayName("正常更换手机号 - 验证码正确、手机号未占用，应返回true")
    void changePhone_Success() {
        // ---- 准备测试数据 ----
        ChangePhoneDTO dto = new ChangePhoneDTO();
        dto.setUserId(TEST_USER_ID);
        dto.setNewPhone(NEW_PHONE);
        dto.setSmsCode(CORRECT_SMS_CODE);

        // ---- 配置模拟行为 ----
        // Redis 中存储的验证码是正确的
        when(redisUtil.get("SMS_CODE:" + NEW_PHONE)).thenReturn(CORRECT_SMS_CODE);
        // 数据库中存在该用户
        when(userMapper.selectByUserId(TEST_USER_ID)).thenReturn(testUser);
        // 新手机号没有被其他用户绑定
        when(userMapper.selectByPhone(NEW_PHONE)).thenReturn(null);
        // 数据库更新成功
        when(userMapper.update(any(User.class))).thenReturn(1);
        // 删除验证码成功
        when(redisUtil.delete("SMS_CODE:" + NEW_PHONE)).thenReturn(true);

        // ---- 执行被测方法 ----
        boolean result = doctorService.changePhone(dto);

        // ---- 验证结果 ----
        assertTrue(result, "更换手机号应返回 true");

        // ---- 验证交互 ----
        // 验证 Redis 查询被调用了1次
        verify(redisUtil, times(1)).get("SMS_CODE:" + NEW_PHONE);
        // 验证用户查询被调用了1次
        verify(userMapper, times(1)).selectByUserId(TEST_USER_ID);
        // 验证手机号查重被调用了1次
        verify(userMapper, times(1)).selectByPhone(NEW_PHONE);
        // 验证用户更新被调用了1次
        verify(userMapper, times(1)).update(any(User.class));
        // 验证验证码被删除了1次（使用后应清除，防止重复使用）
        verify(redisUtil, times(1)).delete("SMS_CODE:" + NEW_PHONE);
    }

    // ==================== 异常场景测试 ====================

    /**
     * 测试用例：验证码错误
     *
     * <p><b>【场景描述】</b></p>
     * <p>
     * 用户输入的验证码与 Redis 中存储的不一致，
     * 应在验证码校验阶段就抛出异常，不会继续执行后续逻辑。
     * </p>
     */
    @Test
    @DisplayName("验证码错误 - 应抛出BusinessException")
    void changePhone_WrongSmsCode_ThrowsException() {
        // ---- 准备测试数据 ----
        ChangePhoneDTO dto = new ChangePhoneDTO();
        dto.setUserId(TEST_USER_ID);
        dto.setNewPhone(NEW_PHONE);
        dto.setSmsCode(WRONG_SMS_CODE); // 错误的验证码

        // ---- 配置模拟行为 ----
        // Redis 中存储的是正确的验证码
        when(redisUtil.get("SMS_CODE:" + NEW_PHONE)).thenReturn(CORRECT_SMS_CODE);

        // ---- 执行并验证异常 ----
        BusinessException exception = assertThrows(BusinessException.class,
                () -> doctorService.changePhone(dto),
                "验证码错误时应抛出 BusinessException");

        assertTrue(exception.getMessage().contains("验证码错误") || exception.getMessage().contains("过期"),
                "异常消息应包含'验证码错误'或'过期'");

        // 验证码错误时，不应该去查询用户或更新数据库
        verify(userMapper, never()).selectByUserId(anyLong());
        verify(userMapper, never()).update(any(User.class));
    }

    /**
     * 测试用例：验证码已过期（Redis 中不存在）
     *
     * <p><b>【场景描述】</b></p>
     * <p>
     * Redis 中查不到验证码（可能已过期被自动清除），
     * 应抛出"验证码错误或已过期"异常。
     * </p>
     */
    @Test
    @DisplayName("验证码已过期（Redis中不存在） - 应抛出BusinessException")
    void changePhone_SmsCodeExpired_ThrowsException() {
        // ---- 准备测试数据 ----
        ChangePhoneDTO dto = new ChangePhoneDTO();
        dto.setUserId(TEST_USER_ID);
        dto.setNewPhone(NEW_PHONE);
        dto.setSmsCode(CORRECT_SMS_CODE);

        // ---- 配置模拟行为 ----
        // Redis 中查不到验证码（返回 null）
        when(redisUtil.get("SMS_CODE:" + NEW_PHONE)).thenReturn(null);

        // ---- 执行并验证异常 ----
        BusinessException exception = assertThrows(BusinessException.class,
                () -> doctorService.changePhone(dto),
                "验证码过期时应抛出 BusinessException");

        assertTrue(exception.getMessage().contains("验证码错误") || exception.getMessage().contains("过期"),
                "异常消息应包含'验证码错误'或'过期'");

        // 验证码过期时，不应该执行后续操作
        verify(userMapper, never()).update(any(User.class));
    }

    /**
     * 测试用例：用户不存在
     *
     * <p><b>【场景描述】</b></p>
     * <p>
     * 验证码正确，但对应的 userId 在数据库中找不到用户记录。
     * </p>
     */
    @Test
    @DisplayName("用户不存在 - 应抛出BusinessException")
    void changePhone_UserNotFound_ThrowsException() {
        // ---- 准备测试数据 ----
        ChangePhoneDTO dto = new ChangePhoneDTO();
        dto.setUserId(999L);
        dto.setNewPhone(NEW_PHONE);
        dto.setSmsCode(CORRECT_SMS_CODE);

        // ---- 配置模拟行为 ----
        when(redisUtil.get("SMS_CODE:" + NEW_PHONE)).thenReturn(CORRECT_SMS_CODE);
        when(userMapper.selectByUserId(999L)).thenReturn(null);

        // ---- 执行并验证异常 ----
        BusinessException exception = assertThrows(BusinessException.class,
                () -> doctorService.changePhone(dto),
                "用户不存在时应抛出 BusinessException");

        assertTrue(exception.getMessage().contains("用户不存在"),
                "异常消息应包含'用户不存在'");

        // 用户不存在时，不应该检查手机号或更新
        verify(userMapper, never()).selectByPhone(anyString());
        verify(userMapper, never()).update(any(User.class));
    }

    /**
     * 测试用例：新手机号已被其他用户绑定
     *
     * <p><b>【场景描述】</b></p>
     * <p>
     * 验证码正确，用户也存在，但要更换的新手机号已经被别的用户绑定了。
     * 一个手机号只能绑定一个账号，这是为了保证账号唯一性。
     * </p>
     *
     * <p><b>【生活化比喻】</b></p>
     * <p>
     * 就像你去移动营业厅换手机号，但新号码已经被别人注册了，
     * 营业员会告诉你"这个号码有人用了，换一个吧"。
     * </p>
     */
    @Test
    @DisplayName("新手机号已被其他用户绑定 - 应抛出BusinessException")
    void changePhone_PhoneAlreadyBound_ThrowsException() {
        // ---- 准备测试数据 ----
        ChangePhoneDTO dto = new ChangePhoneDTO();
        dto.setUserId(TEST_USER_ID);
        dto.setNewPhone(NEW_PHONE);
        dto.setSmsCode(CORRECT_SMS_CODE);

        // 模拟新手机号已被另一个用户绑定
        User anotherUser = new User();
        anotherUser.setUserId(2L);
        anotherUser.setPhone(NEW_PHONE);

        // ---- 配置模拟行为 ----
        when(redisUtil.get("SMS_CODE:" + NEW_PHONE)).thenReturn(CORRECT_SMS_CODE);
        when(userMapper.selectByUserId(TEST_USER_ID)).thenReturn(testUser);
        when(userMapper.selectByPhone(NEW_PHONE)).thenReturn(anotherUser);

        // ---- 执行并验证异常 ----
        BusinessException exception = assertThrows(BusinessException.class,
                () -> doctorService.changePhone(dto),
                "手机号已被占用时应抛出 BusinessException");

        assertTrue(exception.getMessage().contains("已被其他用户绑定"),
                "异常消息应包含'已被其他用户绑定'");

        // 手机号被占用时，不应该执行更新操作
        verify(userMapper, never()).update(any(User.class));
    }

    /**
     * 测试用例：数据库更新失败
     *
     * <p><b>【场景描述】</b></p>
     * <p>
     * 所有校验都通过了，但数据库更新操作返回影响行数为0。
     * </p>
     */
    @Test
    @DisplayName("数据库更新失败（影响行数为0） - 应抛出BusinessException")
    void changePhone_UpdateFailed_ThrowsException() {
        // ---- 准备测试数据 ----
        ChangePhoneDTO dto = new ChangePhoneDTO();
        dto.setUserId(TEST_USER_ID);
        dto.setNewPhone(NEW_PHONE);
        dto.setSmsCode(CORRECT_SMS_CODE);

        // ---- 配置模拟行为 ----
        when(redisUtil.get("SMS_CODE:" + NEW_PHONE)).thenReturn(CORRECT_SMS_CODE);
        when(userMapper.selectByUserId(TEST_USER_ID)).thenReturn(testUser);
        when(userMapper.selectByPhone(NEW_PHONE)).thenReturn(null);
        // 模拟数据库更新失败
        when(userMapper.update(any(User.class))).thenReturn(0);

        // ---- 执行并验证异常 ----
        BusinessException exception = assertThrows(BusinessException.class,
                () -> doctorService.changePhone(dto),
                "数据库更新失败时应抛出 BusinessException");

        assertTrue(exception.getMessage().contains("更换手机号失败"),
                "异常消息应包含'更换手机号失败'");

        // 更新失败时，不应该删除验证码（因为更换没有成功）
        verify(redisUtil, never()).delete(anyString());
    }

    // ==================== 随堂练习题 ====================
    // 1. 为什么在验证码错误的测试中，要验证 userMapper.selectByUserId 从未被调用（never）？
    //    如果不加这个验证，代码可能存在什么隐患？
    //
    // 2. 如果要测试"验证码正确但用户输入了空字符串"的场景，
    //    RedisUtil.get() 应该返回什么？这个场景和"验证码过期"有什么区别？
}
