package com.cdut.zhyldocservice.service;

import com.cdut.zhyldocservice.entity.Doctor;
import com.cdut.zhyldocservice.exception.BusinessException;
import com.cdut.zhyldocservice.mapper.*;
import com.cdut.zhyldocservice.service.impl.DoctorServiceImpl;
import com.cdut.zhyldocservice.util.PasswordUtil;
import com.cdut.zhyldocservice.util.RedisUtil;
import com.cdut.zhyldocservice.vo.DoctorDashboardVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 工作台统计功能 - 单元测试类
 *
 * <p><b>【测试目标】</b></p>
 * <p>
 * 针对 {@link DoctorServiceImpl#getDoctorDashboard(Long)} 方法进行全面测试，
 * 覆盖以下场景：
 * <ul>
 *   <li>正常获取工作台统计数据（所有统计项都有数据）</li>
 *   <li>医生不存在时抛出异常</li>
 *   <li>所有统计数据都为0的情况（新医生刚入职）</li>
 *   <li>部分统计数据为0的情况</li>
 *   <li>验证返回的 DashboardVO 各字段值正确</li>
 *   <li>验证各 Mapper 方法的调用参数正确</li>
 * </ul>
 * </p>
 *
 * <p><b>【测试策略】</b></p>
 * <p>
 * 由于 getDoctorDashboard 方法涉及多个 Mapper 的统计查询，
 * 需要模拟所有相关 Mapper 的返回值，然后验证最终 DashboardVO 中的
 * 各字段值是否与模拟数据一致。
 * </p>
 *
 * <p><b>【生活化比喻】</b></p>
 * <p>
 * 工作台就像一个"数据仪表盘"——汽车仪表盘上的速度表、油量表、水温表
 * 分别从不同传感器获取数据。我们测试时模拟每个传感器的读数，
 * 然后检查仪表盘上显示的数字对不对。
 * </p>
 *
 * @author ZHYL Team
 * @since 2026-06-26
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("工作台统计功能测试")
class DoctorDashboardServiceTest {

    // ==================== Mock 依赖对象 ====================

    @Mock
    private DoctorMapper doctorMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private AccountMapper accountMapper;

    @Mock
    private AccountTransactionMapper accountTransactionMapper;

    @Mock
    private HealthAlertMapper healthAlertMapper;

    @Mock
    private HealthAssessmentMapper healthAssessmentMapper;

    @Mock
    private FollowupPlanMapper followupPlanMapper;

    @Mock
    private FollowupRecordMapper followupRecordMapper;

    @Mock
    private PasswordUtil passwordUtil;

    @Mock
    private RedisUtil redisUtil;

    // ==================== 被测对象 ====================

    @InjectMocks
    private DoctorServiceImpl doctorService;

    // ==================== 测试常量 ====================

    private static final Long TEST_DOCTOR_ID = 100L;
    private static final Long TEST_USER_ID = 1L;

    private Doctor testDoctor;

    @BeforeEach
    void setUp() {
        testDoctor = new Doctor();
        testDoctor.setDoctorId(TEST_DOCTOR_ID);
        testDoctor.setUserId(TEST_USER_ID);
        testDoctor.setName("张医生");
        testDoctor.setTitle("主任医师");
        testDoctor.setDepartment("内科");
        testDoctor.setInstitution("市第一人民医院");
    }

    // ==================== 正常场景测试 ====================

    /**
     * 测试用例：正常获取工作台统计数据
     *
     * <p><b>【场景描述】</b></p>
     * <p>
     * 医生存在，且各项统计数据都有值。验证返回的 DashboardVO 中
     * 每个字段都与模拟的 Mapper 返回值一致。
     * </p>
     */
    @Test
    @DisplayName("正常获取工作台统计 - 所有统计项有数据，各字段值应正确")
    void getDoctorDashboard_AllDataPresent_ReturnsCorrectStats() {
        // ---- 配置模拟行为 ----
        // 医生存在
        when(doctorMapper.selectByDoctorId(TEST_DOCTOR_ID)).thenReturn(testDoctor);
        // 模拟各项统计数据
        when(doctorMapper.countEldersByDoctorId(TEST_DOCTOR_ID)).thenReturn(25);       // 负责25位老人
        when(doctorMapper.countTodayFollowups(eq(TEST_DOCTOR_ID), any(), any())).thenReturn(5); // 今日5次随访
        when(healthAlertMapper.countUnhandledByDoctorId(TEST_DOCTOR_ID)).thenReturn(3);  // 3条未处理预警
        when(healthAssessmentMapper.countMonthlyByDoctorId(eq(TEST_DOCTOR_ID), any(), any())).thenReturn(12); // 本月12次评估
        when(followupPlanMapper.countActiveByDoctorId(TEST_DOCTOR_ID)).thenReturn(8);    // 8个进行中计划

        // ---- 执行被测方法 ----
        DoctorDashboardVO dashboard = doctorService.getDoctorDashboard(TEST_DOCTOR_ID);

        // ---- 验证结果 ----
        assertNotNull(dashboard, "返回的 DashboardVO 不应为 null");
        assertEquals(25, dashboard.getElderCount(), "负责老人总数应为25");
        assertEquals(5, dashboard.getTodayFollowupCount(), "今日随访数量应为5");
        assertEquals(3, dashboard.getUnhandledAlertCount(), "待处理预警数量应为3");
        assertEquals(12, dashboard.getMonthlyAssessmentCount(), "本月评估数量应为12");
        assertEquals(8, dashboard.getActivePlanCount(), "进行中的随访计划数量应为8");
        assertEquals(8, dashboard.getPendingFollowupCount(), "待随访任务数量应等于进行中计划数量");
    }

    /**
     * 测试用例：新医生入职，所有统计数据都为0
     *
     * <p><b>【场景描述】</b></p>
     * <p>
     * 新入职的医生还没有负责任何老人，所有统计项都返回0。
     * 这种情况就像刚开业的店铺，所有计数器都是0。
     * </p>
     */
    @Test
    @DisplayName("新医生入职 - 所有统计数据为0")
    void getDoctorDashboard_NewDoctor_AllZeros() {
        // ---- 配置模拟行为 ----
        when(doctorMapper.selectByDoctorId(TEST_DOCTOR_ID)).thenReturn(testDoctor);
        when(doctorMapper.countEldersByDoctorId(TEST_DOCTOR_ID)).thenReturn(0);
        when(doctorMapper.countTodayFollowups(eq(TEST_DOCTOR_ID), any(), any())).thenReturn(0);
        when(healthAlertMapper.countUnhandledByDoctorId(TEST_DOCTOR_ID)).thenReturn(0);
        when(healthAssessmentMapper.countMonthlyByDoctorId(eq(TEST_DOCTOR_ID), any(), any())).thenReturn(0);
        when(followupPlanMapper.countActiveByDoctorId(TEST_DOCTOR_ID)).thenReturn(0);

        // ---- 执行被测方法 ----
        DoctorDashboardVO dashboard = doctorService.getDoctorDashboard(TEST_DOCTOR_ID);

        // ---- 验证结果 ----
        assertNotNull(dashboard);
        assertEquals(0, dashboard.getElderCount(), "新医生负责老人数应为0");
        assertEquals(0, dashboard.getTodayFollowupCount(), "新医生今日随访数应为0");
        assertEquals(0, dashboard.getUnhandledAlertCount(), "新医生待处理预警数应为0");
        assertEquals(0, dashboard.getMonthlyAssessmentCount(), "新医生本月评估数应为0");
        assertEquals(0, dashboard.getActivePlanCount(), "新医生进行中计划数应为0");
        assertEquals(0, dashboard.getPendingFollowupCount(), "新医生待随访数应为0");
    }

    /**
     * 测试用例：部分统计数据为0
     *
     * <p><b>【场景描述】</b></p>
     * <p>
     * 医生有负责的老人，但今天没有随访任务，也没有未处理预警。
     * 这种情况很常见——不是每天都有新的预警和随访。
     * </p>
     */
    @Test
    @DisplayName("部分数据为0 - 有老人但无预警和随访")
    void getDoctorDashboard_PartialZeros() {
        // ---- 配置模拟行为 ----
        when(doctorMapper.selectByDoctorId(TEST_DOCTOR_ID)).thenReturn(testDoctor);
        when(doctorMapper.countEldersByDoctorId(TEST_DOCTOR_ID)).thenReturn(15);
        when(doctorMapper.countTodayFollowups(eq(TEST_DOCTOR_ID), any(), any())).thenReturn(0); // 今日无随访
        when(healthAlertMapper.countUnhandledByDoctorId(TEST_DOCTOR_ID)).thenReturn(0);         // 无预警
        when(healthAssessmentMapper.countMonthlyByDoctorId(eq(TEST_DOCTOR_ID), any(), any())).thenReturn(6);
        when(followupPlanMapper.countActiveByDoctorId(TEST_DOCTOR_ID)).thenReturn(3);

        // ---- 执行被测方法 ----
        DoctorDashboardVO dashboard = doctorService.getDoctorDashboard(TEST_DOCTOR_ID);

        // ---- 验证结果 ----
        assertNotNull(dashboard);
        assertEquals(15, dashboard.getElderCount());
        assertEquals(0, dashboard.getTodayFollowupCount(), "今日无随访时应为0");
        assertEquals(0, dashboard.getUnhandledAlertCount(), "无预警时应为0");
        assertEquals(6, dashboard.getMonthlyAssessmentCount());
        assertEquals(3, dashboard.getActivePlanCount());
    }

    // ==================== 异常场景测试 ====================

    /**
     * 测试用例：医生不存在
     *
     * <p><b>【场景描述】</b></p>
     * <p>
     * 传入的 doctorId 在数据库中查不到对应医生，应抛出"医生不存在"异常。
     * 不会执行任何统计查询。
     * </p>
     */
    @Test
    @DisplayName("医生不存在 - 应抛出BusinessException")
    void getDoctorDashboard_DoctorNotFound_ThrowsException() {
        // ---- 配置模拟行为 ----
        when(doctorMapper.selectByDoctorId(999L)).thenReturn(null);

        // ---- 执行并验证异常 ----
        BusinessException exception = assertThrows(BusinessException.class,
                () -> doctorService.getDoctorDashboard(999L),
                "医生不存在时应抛出 BusinessException");

        assertTrue(exception.getMessage().contains("医生不存在"),
                "异常消息应包含'医生不存在'");

        // 医生不存在时，不应该执行任何统计查询
        verify(doctorMapper, never()).countEldersByDoctorId(anyLong());
        verify(healthAlertMapper, never()).countUnhandledByDoctorId(anyLong());
        verify(healthAssessmentMapper, never()).countMonthlyByDoctorId(anyLong(), any(), any());
        verify(followupPlanMapper, never()).countActiveByDoctorId(anyLong());
    }

    // ==================== 交互验证测试 ====================

    /**
     * 测试用例：验证各 Mapper 方法被正确调用
     *
     * <p><b>【场景描述】</b></p>
     * <p>
     * 验证 getDoctorDashboard 方法内部调用了正确的 Mapper 方法，
     * 并且传入的参数是正确的（特别是 doctorId）。
     * </p>
     *
     * <p><b>【验证要点】</b></p>
     * <ul>
     *   <li>doctorMapper.selectByDoctorId 被调用1次，参数为指定的 doctorId</li>
     *   <li>doctorMapper.countEldersByDoctorId 被调用1次</li>
     *   <li>doctorMapper.countTodayFollowups 被调用1次，且传入了时间范围参数</li>
     *   <li>healthAlertMapper.countUnhandledByDoctorId 被调用1次</li>
     *   <li>healthAssessmentMapper.countMonthlyByDoctorId 被调用1次，且传入了时间范围参数</li>
     *   <li>followupPlanMapper.countActiveByDoctorId 被调用1次</li>
     * </ul>
     */
    @Test
    @DisplayName("验证各Mapper方法被正确调用")
    void getDoctorDashboard_VerifyMapperInteractions() {
        // ---- 配置模拟行为 ----
        when(doctorMapper.selectByDoctorId(TEST_DOCTOR_ID)).thenReturn(testDoctor);
        when(doctorMapper.countEldersByDoctorId(TEST_DOCTOR_ID)).thenReturn(10);
        when(doctorMapper.countTodayFollowups(eq(TEST_DOCTOR_ID), any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(2);
        when(healthAlertMapper.countUnhandledByDoctorId(TEST_DOCTOR_ID)).thenReturn(1);
        when(healthAssessmentMapper.countMonthlyByDoctorId(eq(TEST_DOCTOR_ID), any(LocalDateTime.class), any(LocalDateTime.class))).thenReturn(5);
        when(followupPlanMapper.countActiveByDoctorId(TEST_DOCTOR_ID)).thenReturn(4);

        // ---- 执行被测方法 ----
        doctorService.getDoctorDashboard(TEST_DOCTOR_ID);

        // ---- 验证交互 ----
        // 验证查询医生信息被调用了1次
        verify(doctorMapper, times(1)).selectByDoctorId(TEST_DOCTOR_ID);
        // 验证统计老人数被调用了1次
        verify(doctorMapper, times(1)).countEldersByDoctorId(TEST_DOCTOR_ID);
        // 验证统计今日随访被调用了1次，且传入了时间范围（any()表示不关心具体值，只关心类型）
        verify(doctorMapper, times(1)).countTodayFollowups(eq(TEST_DOCTOR_ID), any(LocalDateTime.class), any(LocalDateTime.class));
        // 验证统计未处理预警被调用了1次
        verify(healthAlertMapper, times(1)).countUnhandledByDoctorId(TEST_DOCTOR_ID);
        // 验证统计月度评估被调用了1次
        verify(healthAssessmentMapper, times(1)).countMonthlyByDoctorId(eq(TEST_DOCTOR_ID), any(LocalDateTime.class), any(LocalDateTime.class));
        // 验证统计进行中计划被调用了1次
        verify(followupPlanMapper, times(1)).countActiveByDoctorId(TEST_DOCTOR_ID);
    }

    /**
     * 测试用例：待随访任务数量等于进行中的随访计划数量
     *
     * <p><b>【场景描述】</b></p>
     * <p>
     * 根据业务逻辑，{@code pendingFollowupCount} 的值应该等于 {@code activePlanCount}，
     * 因为待随访任务数量就是进行中的随访计划数量。
     * </p>
     */
    @Test
    @DisplayName("待随访任务数量应等于进行中的随访计划数量")
    void getDoctorDashboard_PendingFollowupEqualsActivePlan() {
        // ---- 配置模拟行为 ----
        when(doctorMapper.selectByDoctorId(TEST_DOCTOR_ID)).thenReturn(testDoctor);
        when(doctorMapper.countEldersByDoctorId(TEST_DOCTOR_ID)).thenReturn(0);
        when(doctorMapper.countTodayFollowups(eq(TEST_DOCTOR_ID), any(), any())).thenReturn(0);
        when(healthAlertMapper.countUnhandledByDoctorId(TEST_DOCTOR_ID)).thenReturn(0);
        when(healthAssessmentMapper.countMonthlyByDoctorId(eq(TEST_DOCTOR_ID), any(), any())).thenReturn(0);
        // 模拟进行中的随访计划数量为 7
        when(followupPlanMapper.countActiveByDoctorId(TEST_DOCTOR_ID)).thenReturn(7);

        // ---- 执行被测方法 ----
        DoctorDashboardVO dashboard = doctorService.getDoctorDashboard(TEST_DOCTOR_ID);

        // ---- 验证结果 ----
        assertEquals(dashboard.getActivePlanCount(), dashboard.getPendingFollowupCount(),
                "待随访任务数量应始终等于进行中的随访计划数量");
        assertEquals(7, dashboard.getPendingFollowupCount(),
                "待随访任务数量应为7");
    }

    // ==================== 随堂练习题 ====================
    // 1. 如果 getDoctorDashboard 方法中忘记设置 pendingFollowupCount，
    //    哪个测试用例会失败？为什么这个验证很重要？
    //
    // 2. 如果要在测试中验证"今日随访"统计使用了正确的时间范围（今天的0点到24点），
    //    应该怎样修改 when() 和 verify() 的参数匹配？提示：使用 ArgumentCaptor。
}
