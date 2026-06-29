package com.cdut.zhyldocservice.service;

import com.cdut.zhyldocservice.dto.RegisterDTO;
import com.cdut.zhyldocservice.entity.Doctor;
import com.cdut.zhyldocservice.entity.User;
import com.cdut.zhyldocservice.exception.BusinessException;
import com.cdut.zhyldocservice.mapper.DoctorMapper;
import com.cdut.zhyldocservice.mapper.UserMapper;
import com.cdut.zhyldocservice.service.impl.AuthServiceImpl;
import com.cdut.zhyldocservice.util.JwtUtil;
import com.cdut.zhyldocservice.util.PasswordUtil;
import com.cdut.zhyldocservice.util.RedisUtil;
import com.cdut.zhyldocservice.vo.RegisterVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * 用户注册功能 - 单元测试类
 *
 * <p><b>【测试目标】</b></p>
 * <p>针对 {@link AuthServiceImpl#register(RegisterDTO)} 进行全面测试</p>
 *
 * <p><b>【覆盖场景】</b></p>
 * <ul>
 *   <li>注册成功（完整流程：用户表 + 医生表 + JWT生成）</li>
 *   <li>注册失败 - 两次密码不一致</li>
 *   <li>注册失败 - 用户名已存在</li>
 *   <li>注册失败 - 手机号已被绑定</li>
 *   <li>注册失败 - 用户表插入失败</li>
 *   <li>注册失败 - 医生表插入失败</li>
 *   <li>验证密码加密调用</li>
 *   <li>验证默认角色为DOCTOR</li>
 * </ul>
 *
 * @author ZHYL Team
 * @since 2026-06-26
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("用户注册功能测试")
class RegisterServiceTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private DoctorMapper doctorMapper;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private PasswordUtil passwordUtil;

    @Mock
    private RedisUtil redisUtil;

    @InjectMocks
    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        // 设置JWT过期时间
        ReflectionTestUtils.setField(authService, "jwtExpiration", 86400000L);
    }

    private RegisterDTO buildValidDTO() {
        RegisterDTO dto = new RegisterDTO();
        dto.setUsername("testdoctor");
        dto.setPassword("Password123");
        dto.setConfirmPassword("Password123");
        dto.setPhone("13800138000");
        dto.setName("张医生");
        dto.setSmsCode("123456");
        return dto;
    }

    @Nested
    @DisplayName("注册成功场景")
    class RegisterSuccessTests {

        @Test
        @DisplayName("注册成功 - 完整流程验证")
        void register_Success() {
            // ---- 准备测试数据 ----
            RegisterDTO dto = buildValidDTO();

            // ---- 配置模拟行为 ----
            // 模拟短信验证码验证通过
            String smsKey = "sms:code:" + dto.getPhone();
            when(redisUtil.get(smsKey, String.class)).thenReturn("123456");
            
            when(userMapper.countByUsername("testdoctor")).thenReturn(0);
            when(userMapper.selectByPhone("13800138000")).thenReturn(null);
            when(passwordUtil.encode("Password123")).thenReturn("$2a$10$encodedPassword");

            when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                user.setUserId(100L);
                return 1;
            });

            when(doctorMapper.insert(any(Doctor.class))).thenAnswer(invocation -> {
                Doctor doctor = invocation.getArgument(0);
                doctor.setDoctorId(200L);
                return 1;
            });

            when(jwtUtil.generateToken(100L, "testdoctor", "DOCTOR"))
                    .thenReturn("mock-jwt-token");

            // ---- 执行被测方法 ----
            RegisterVO result = authService.register(dto);

            // ---- 验证结果 ----
            assertNotNull(result, "注册结果不应为null");
            assertEquals(100L, result.getUserId(), "应返回用户ID");
            assertEquals("testdoctor", result.getUsername(), "应返回用户名");
            assertEquals("DOCTOR", result.getRole(), "角色应为DOCTOR");
            assertEquals("mock-jwt-token", result.getToken(), "应返回JWT令牌");
            assertEquals(200L, result.getDoctorId(), "应返回医生ID");
            assertEquals("张医生", result.getDoctorName(), "应返回医生姓名");
            assertEquals(86400000L, result.getExpiration(), "应返回过期时间");

            // 验证密码加密被调用
            verify(passwordUtil, times(1)).encode("Password123");

            // 验证用户表插入
            ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
            verify(userMapper, times(1)).insert(userCaptor.capture());
            assertEquals("testdoctor", userCaptor.getValue().getUsername());
            assertEquals("$2a$10$encodedPassword", userCaptor.getValue().getPasswordHash());
            assertEquals("DOCTOR", userCaptor.getValue().getRole());
            assertEquals("13800138000", userCaptor.getValue().getPhone());
            assertEquals(1, userCaptor.getValue().getStatus());

            // 验证医生表插入
            ArgumentCaptor<Doctor> doctorCaptor = ArgumentCaptor.forClass(Doctor.class);
            verify(doctorMapper, times(1)).insert(doctorCaptor.capture());
            assertEquals(100L, doctorCaptor.getValue().getUserId());
            assertEquals("张医生", doctorCaptor.getValue().getName());
        }

        @Test
        @DisplayName("注册成功 - 未指定角色，默认为DOCTOR")
        void register_DefaultRole_Success() {
            RegisterDTO dto = buildValidDTO();
            dto.setRole(null);

            // 模拟短信验证码验证通过
            String smsKey = "sms:code:" + dto.getPhone();
            when(redisUtil.get(smsKey, String.class)).thenReturn("123456");

            when(userMapper.countByUsername(anyString())).thenReturn(0);
            when(userMapper.selectByPhone(anyString())).thenReturn(null);
            when(passwordUtil.encode(anyString())).thenReturn("encoded");
            when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                user.setUserId(101L);
                return 1;
            });
            when(doctorMapper.insert(any(Doctor.class))).thenReturn(1);
            when(jwtUtil.generateToken(anyLong(), anyString(), anyString())).thenReturn("token");

            RegisterVO result = authService.register(dto);

            assertEquals("DOCTOR", result.getRole(), "未指定角色时应默认为DOCTOR");
        }
    }

    @Nested
    @DisplayName("注册失败场景")
    class RegisterFailureTests {

        @Test
        @DisplayName("注册失败 - 两次密码不一致")
        void register_PasswordMismatch_ThrowsException() {
            RegisterDTO dto = buildValidDTO();
            dto.setConfirmPassword("DifferentPassword");

            BusinessException exception = assertThrows(BusinessException.class,
                    () -> authService.register(dto));

            assertTrue(exception.getMessage().contains("两次输入的密码不一致"));

            // 不应该调用任何数据库操作
            verify(userMapper, never()).insert(any());
            verify(doctorMapper, never()).insert(any());
        }

        @Test
        @DisplayName("注册失败 - 用户名已存在")
        void register_UsernameExists_ThrowsException() {
            RegisterDTO dto = buildValidDTO();

            // 模拟短信验证码验证通过
            String smsKey = "sms:code:" + dto.getPhone();
            when(redisUtil.get(smsKey, String.class)).thenReturn("123456");

            when(userMapper.countByUsername("testdoctor")).thenReturn(1);

            BusinessException exception = assertThrows(BusinessException.class,
                    () -> authService.register(dto));

            assertTrue(exception.getMessage().contains("用户名已存在"));
            verify(userMapper, never()).insert(any());
        }

        @Test
        @DisplayName("注册失败 - 手机号已被绑定")
        void register_PhoneExists_ThrowsException() {
            RegisterDTO dto = buildValidDTO();

            // 模拟短信验证码验证通过
            String smsKey = "sms:code:" + dto.getPhone();
            when(redisUtil.get(smsKey, String.class)).thenReturn("123456");

            when(userMapper.countByUsername("testdoctor")).thenReturn(0);
            when(userMapper.selectByPhone("13800138000")).thenReturn(new User());

            BusinessException exception = assertThrows(BusinessException.class,
                    () -> authService.register(dto));

            assertTrue(exception.getMessage().contains("该手机号已被其他账号绑定"));
            verify(userMapper, never()).insert(any());
        }

        @Test
        @DisplayName("注册失败 - 用户表插入失败")
        void register_UserInsertFailed_ThrowsException() {
            RegisterDTO dto = buildValidDTO();

            // 模拟短信验证码验证通过
            String smsKey = "sms:code:" + dto.getPhone();
            when(redisUtil.get(smsKey, String.class)).thenReturn("123456");

            when(userMapper.countByUsername(anyString())).thenReturn(0);
            when(userMapper.selectByPhone(anyString())).thenReturn(null);
            when(passwordUtil.encode(anyString())).thenReturn("encoded");
            when(userMapper.insert(any(User.class))).thenReturn(0);

            BusinessException exception = assertThrows(BusinessException.class,
                    () -> authService.register(dto));

            assertTrue(exception.getMessage().contains("注册失败"));
            verify(doctorMapper, never()).insert(any());
        }

        @Test
        @DisplayName("注册失败 - 医生表插入失败")
        void register_DoctorInsertFailed_ThrowsException() {
            RegisterDTO dto = buildValidDTO();

            // 模拟短信验证码验证通过
            String smsKey = "sms:code:" + dto.getPhone();
            when(redisUtil.get(smsKey, String.class)).thenReturn("123456");

            when(userMapper.countByUsername(anyString())).thenReturn(0);
            when(userMapper.selectByPhone(anyString())).thenReturn(null);
            when(passwordUtil.encode(anyString())).thenReturn("encoded");
            when(userMapper.insert(any(User.class))).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                user.setUserId(100L);
                return 1;
            });
            when(doctorMapper.insert(any(Doctor.class))).thenReturn(0);

            BusinessException exception = assertThrows(BusinessException.class,
                    () -> authService.register(dto));

            assertTrue(exception.getMessage().contains("创建医生档案失败"));
        }
    }
}