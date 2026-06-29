package com.cdut.zhyldocservice.service;

import com.cdut.zhyldocservice.dto.ChangePasswordDTO;
import com.cdut.zhyldocservice.entity.User;
import com.cdut.zhyldocservice.exception.BusinessException;
import com.cdut.zhyldocservice.mapper.UserMapper;
import com.cdut.zhyldocservice.service.impl.DoctorServiceImpl;
import com.cdut.zhyldocservice.util.PasswordUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 修改密码功能 - 单元测试类
 *
 * <p><b>【测试目标】</b></p>
 * <p>
 * 针对 {@link DoctorServiceImpl#changePassword(ChangePasswordDTO)} 方法进行全面测试，
 * 覆盖以下场景：
 * <ul>
 *   <li>正常修改密码（旧密码正确、新密码与确认密码一致）</li>
 *   <li>两次输入的新密码不一致</li>
 *   <li>用户不存在</li>
 *   <li>旧密码验证失败</li>
 *   <li>数据库更新失败（影响行数为0）</li>
 * </ul>
 * </p>
 *
 * <p><b>【测试策略】</b></p>
 * <p>
 * 采用 Mockito 模拟（Mock）所有外部依赖（UserMapper、PasswordUtil），
 * 隔离测试 Service 层的业务逻辑，不依赖真实数据库或 Redis。
 * 这就像在实验室里单独测试一个零件的功能，而不是把整台机器都启动起来。
 * </p>
 *
 * <p><b>【运行方式】</b></p>
 * <pre>
 *   mvn test -Dtest=ChangePasswordServiceTest
 * </pre>
 *
 * @author ZHYL Team
 * @since 2026-06-26
 */
@ExtendWith(MockitoExtension.class) // 启用 Mockito 注解支持，自动创建 Mock 对象
@DisplayName("修改密码功能测试")
class ChangePasswordServiceTest {

    // ==================== Mock 依赖对象 ====================

    /**
     * 模拟用户 Mapper 接口
     * <p>
     * 生活化比喻：就像一个"假数据库"，我们告诉它在什么情况下返回什么数据，
     * 这样测试就不需要真正连接数据库了。
     * </p>
     */
    @Mock
    private UserMapper userMapper;

    /**
     * 模拟密码工具类
     * <p>
     * 用于密码加密和验证的模拟对象，避免测试依赖真实的 BCrypt 算法。
     * </p>
     */
    @Mock
    private PasswordUtil passwordUtil;

    // ==================== 被测对象 ====================

    /**
     * 注入模拟依赖到 DoctorServiceImpl 实例中
     * <p>
     * {@code @InjectMocks} 会自动把上面标注了 {@code @Mock} 的对象
     * 注入到 DoctorServiceImpl 的对应字段中（通过 {@code @Resource} 注解匹配）。
     * 就像给一个假人装上各种假器官来做手术演练。
     * </p>
     */
    @InjectMocks
    private DoctorServiceImpl doctorService;

    // ==================== 测试数据准备 ====================

    /**
     * 测试用的用户ID
     */
    private static final Long TEST_USER_ID = 1L;

    /**
     * 测试用的旧密码（明文）
     */
    private static final String OLD_PASSWORD = "oldPass123";

    /**
     * 测试用的新密码（明文）
     */
    private static final String NEW_PASSWORD = "newPass456";

    /**
     * 测试用的密码哈希值（模拟数据库中存储的加密密码）
     */
    private static final String OLD_PASSWORD_HASH = "$2a$10$oldHashValue";

    /**
     * 测试用的新密码哈希值
     */
    private static final String NEW_PASSWORD_HASH = "$2a$10$newHashValue";

    /**
     * 测试用的用户对象
     */
    private User testUser;

    /**
     * 每个测试方法执行前的初始化操作
     * <p>
     * {@code @BeforeEach} 注解表示在每个 {@code @Test} 方法运行前都会执行此方法，
     * 确保每个测试都在相同的初始条件下运行，避免测试之间互相影响。
     * 就像每次考试前都把试卷重新发一份新的。
     * </p>
     */
    @BeforeEach
    void setUp() {
        // 构造一个测试用户对象，模拟数据库中查出来的用户数据
        testUser = new User();
        testUser.setUserId(TEST_USER_ID);
        testUser.setUsername("doctor_zhang");
        testUser.setPasswordHash(OLD_PASSWORD_HASH); // 数据库中存储的是加密后的密码
        testUser.setRole("DOCTOR");
        testUser.setPhone("13800138000");
        testUser.setStatus(1);
    }

    // ==================== 正常场景测试 ====================

    /**
     * 测试用例：正常修改密码成功
     *
     * <p><b>【场景描述】</b></p>
     * <p>
     * 用户输入正确的旧密码，新密码和确认密码一致，期望修改成功返回 true。
     * </p>
     *
     * <p><b>【验证步骤】</b></p>
     * <ol>
     *   <li>模拟数据库查询返回存在的用户</li>
     *   <li>模拟密码工具验证旧密码正确</li>
     *   <li>模拟密码工具加密新密码</li>
     *   <li>模拟数据库更新密码成功（影响1行）</li>
     *   <li>断言返回值为 true</li>
     *   <li>验证数据库更新方法被调用了一次</li>
     * </ol>
     */
    @Test
    @DisplayName("正常修改密码 - 旧密码正确、新密码一致，应返回true")
    void changePassword_Success() {
        // ---- 准备测试数据（Arrange） ----
        // 构造修改密码的 DTO 对象
        ChangePasswordDTO dto = new ChangePasswordDTO();
        dto.setUserId(TEST_USER_ID);
        dto.setOldPassword(OLD_PASSWORD);
        dto.setNewPassword(NEW_PASSWORD);
        dto.setConfirmPassword(NEW_PASSWORD); // 确认密码与新密码一致

        // ---- 配置模拟行为（Mock Setup） ----
        // 当调用 userMapper.selectByUserId 时，返回测试用户
        when(userMapper.selectByUserId(TEST_USER_ID)).thenReturn(testUser);
        // 当调用 passwordUtil.matches 验证旧密码时，返回 true（表示旧密码正确）
        when(passwordUtil.matches(OLD_PASSWORD, OLD_PASSWORD_HASH)).thenReturn(true);
        // 当调用 passwordUtil.encode 加密新密码时，返回新密码哈希
        when(passwordUtil.encode(NEW_PASSWORD)).thenReturn(NEW_PASSWORD_HASH);
        // 当调用 userMapper.updatePassword 更新密码时，返回1（表示更新了1行）
        when(userMapper.updatePassword(eq(TEST_USER_ID), eq(NEW_PASSWORD_HASH))).thenReturn(1);

        // ---- 执行被测方法（Act） ----
        boolean result = doctorService.changePassword(dto);

        // ---- 验证结果（Assert） ----
        // 断言返回值为 true，表示修改成功
        assertTrue(result, "修改密码应返回 true");

        // ---- 验证交互（Verify） ----
        // 验证 userMapper.selectByUserId 被调用了恰好1次
        verify(userMapper, times(1)).selectByUserId(TEST_USER_ID);
        // 验证 passwordUtil.matches 被调用了恰好1次（验证旧密码）
        verify(passwordUtil, times(1)).matches(OLD_PASSWORD, OLD_PASSWORD_HASH);
        // 验证 passwordUtil.encode 被调用了恰好1次（加密新密码）
        verify(passwordUtil, times(1)).encode(NEW_PASSWORD);
        // 验证 userMapper.updatePassword 被调用了恰好1次（更新数据库密码）
        verify(userMapper, times(1)).updatePassword(eq(TEST_USER_ID), eq(NEW_PASSWORD_HASH));
    }

    // ==================== 异常场景测试 ====================

    /**
     * 测试用例：两次输入的新密码不一致
     *
     * <p><b>【场景描述】</b></p>
     * <p>
     * 用户输入的新密码和确认密码不一样，应在业务逻辑最早期就抛出异常，
     * 不会去查询数据库或验证密码。
     * </p>
     *
     * <p><b>【易错点】</b></p>
     * <p>
     * 这个校验是在方法最开头做的，所以 userMapper 根本不会被调用。
     * 如果测试失败，检查一下是不是校验逻辑写错了位置。
     * </p>
     */
    @Test
    @DisplayName("新密码与确认密码不一致 - 应抛出BusinessException")
    void changePassword_PasswordMismatch_ThrowsException() {
        // ---- 准备测试数据 ----
        ChangePasswordDTO dto = new ChangePasswordDTO();
        dto.setUserId(TEST_USER_ID);
        dto.setOldPassword(OLD_PASSWORD);
        dto.setNewPassword("newPass456");
        dto.setConfirmPassword("differentPass789"); // 确认密码与新密码不同

        // ---- 执行并验证异常 ----
        // assertThrows 用于验证某段代码是否会抛出指定类型的异常
        // 就像按下一个按钮，预期会弹出错误提示——如果没有弹出，反而说明有问题
        BusinessException exception = assertThrows(BusinessException.class,
                () -> doctorService.changePassword(dto),
                "新密码与确认密码不一致时应抛出 BusinessException");

        // 验证异常信息包含"不一致"关键字
        assertTrue(exception.getMessage().contains("不一致"),
                "异常消息应包含'不一致'");

        // ---- 验证交互 ----
        // 密码不一致时，不应该去查询数据库（方法在最开始就抛异常了）
        verify(userMapper, never()).selectByUserId(anyLong());
    }

    /**
     * 测试用例：用户不存在
     *
     * <p><b>【场景描述】</b></p>
     * <p>
     * 传入的 userId 在数据库中查不到对应记录（可能被删除了），
     * 应抛出"用户不存在"异常。
     * </p>
     */
    @Test
    @DisplayName("用户不存在 - 应抛出BusinessException")
    void changePassword_UserNotFound_ThrowsException() {
        // ---- 准备测试数据 ----
        ChangePasswordDTO dto = new ChangePasswordDTO();
        dto.setUserId(999L); // 一个不存在的用户ID
        dto.setOldPassword(OLD_PASSWORD);
        dto.setNewPassword(NEW_PASSWORD);
        dto.setConfirmPassword(NEW_PASSWORD);

        // ---- 配置模拟行为 ----
        // 当查询用户时返回 null，模拟数据库中不存在该用户
        when(userMapper.selectByUserId(999L)).thenReturn(null);

        // ---- 执行并验证异常 ----
        BusinessException exception = assertThrows(BusinessException.class,
                () -> doctorService.changePassword(dto),
                "用户不存在时应抛出 BusinessException");

        // 验证异常信息包含"用户不存在"
        assertTrue(exception.getMessage().contains("用户不存在"),
                "异常消息应包含'用户不存在'");

        // 用户不存在时，不应该尝试更新密码
        verify(userMapper, never()).updatePassword(anyLong(), anyString());
    }

    /**
     * 测试用例：旧密码验证失败
     *
     * <p><b>【场景描述】</b></p>
     * <p>
     * 用户输入的旧密码与数据库中存储的密码不匹配，
     * 应抛出"原密码不正确"异常。
     * </p>
     *
     * <p><b>【易错点】</b></p>
     * <p>
     * 注意 passwordUtil.matches() 的参数顺序：第一个是明文密码，第二个是数据库中的哈希值。
     * 搞反了会导致测试通过但实际逻辑错误。
     * </p>
     */
    @Test
    @DisplayName("旧密码不正确 - 应抛出BusinessException")
    void changePassword_WrongOldPassword_ThrowsException() {
        // ---- 准备测试数据 ----
        ChangePasswordDTO dto = new ChangePasswordDTO();
        dto.setUserId(TEST_USER_ID);
        dto.setOldPassword("wrongOldPass"); // 错误的旧密码
        dto.setNewPassword(NEW_PASSWORD);
        dto.setConfirmPassword(NEW_PASSWORD);

        // ---- 配置模拟行为 ----
        when(userMapper.selectByUserId(TEST_USER_ID)).thenReturn(testUser);
        // 模拟旧密码验证失败
        when(passwordUtil.matches("wrongOldPass", OLD_PASSWORD_HASH)).thenReturn(false);

        // ---- 执行并验证异常 ----
        BusinessException exception = assertThrows(BusinessException.class,
                () -> doctorService.changePassword(dto),
                "旧密码不正确时应抛出 BusinessException");

        assertTrue(exception.getMessage().contains("原密码不正确"),
                "异常消息应包含'原密码不正确'");

        // 旧密码错误时，不应该更新数据库密码
        verify(userMapper, never()).updatePassword(anyLong(), anyString());
    }

    /**
     * 测试用例：数据库更新密码失败
     *
     * <p><b>【场景描述】</b></p>
     * <p>
     * 所有校验都通过了，但数据库更新操作返回影响行数为0（可能是数据库连接异常等原因），
     * 应抛出"修改密码失败"异常。
     * </p>
     */
    @Test
    @DisplayName("数据库更新密码失败（影响行数为0） - 应抛出BusinessException")
    void changePassword_UpdateFailed_ThrowsException() {
        // ---- 准备测试数据 ----
        ChangePasswordDTO dto = new ChangePasswordDTO();
        dto.setUserId(TEST_USER_ID);
        dto.setOldPassword(OLD_PASSWORD);
        dto.setNewPassword(NEW_PASSWORD);
        dto.setConfirmPassword(NEW_PASSWORD);

        // ---- 配置模拟行为 ----
        when(userMapper.selectByUserId(TEST_USER_ID)).thenReturn(testUser);
        when(passwordUtil.matches(OLD_PASSWORD, OLD_PASSWORD_HASH)).thenReturn(true);
        when(passwordUtil.encode(NEW_PASSWORD)).thenReturn(NEW_PASSWORD_HASH);
        // 模拟数据库更新失败，返回0行
        when(userMapper.updatePassword(eq(TEST_USER_ID), eq(NEW_PASSWORD_HASH))).thenReturn(0);

        // ---- 执行并验证异常 ----
        BusinessException exception = assertThrows(BusinessException.class,
                () -> doctorService.changePassword(dto),
                "数据库更新失败时应抛出 BusinessException");

        assertTrue(exception.getMessage().contains("修改密码失败"),
                "异常消息应包含'修改密码失败'");
    }

    // ==================== 随堂练习题 ====================
    // 1. 如果把 changePassword 方法中 "新密码与确认密码不一致" 的校验去掉，
    //    上面的哪个测试用例会失败？为什么？
    //
    // 2. 如果要新增一个测试用例："新密码为空字符串"，
    //    应该在测试类中添加什么注解来验证 DTO 的 @NotBlank 校验？
}
