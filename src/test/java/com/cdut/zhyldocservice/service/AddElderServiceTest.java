package com.cdut.zhyldocservice.service;

import com.cdut.zhyldocservice.dto.ElderDTO;
import com.cdut.zhyldocservice.dto.HealthRecordDTO;
import com.cdut.zhyldocservice.entity.Elder;
import com.cdut.zhyldocservice.entity.HealthRecord;
import com.cdut.zhyldocservice.exception.BusinessException;
import com.cdut.zhyldocservice.mapper.ElderMapper;
import com.cdut.zhyldocservice.mapper.HealthRecordMapper;
import com.cdut.zhyldocservice.mapper.UserMapper;
import com.cdut.zhyldocservice.service.impl.ElderServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 新增老人档案功能 - 单元测试类
 *
 * <p><b>【测试目标】</b></p>
 * <p>
 * 针对以下两个新增功能进行全面测试：
 * <ul>
 *   <li>{@link ElderServiceImpl#addElder(ElderDTO)} - 新增老人基本档案</li>
 *   <li>{@link ElderServiceImpl#addHealthRecord(HealthRecordDTO)} - 新增健康档案</li>
 * </ul>
 * </p>
 *
 * <p><b>【覆盖场景】</b></p>
 * <ul>
 *   <li>新增老人档案成功（含默认风险等级、自定义风险等级）</li>
 *   <li>新增老人档案失败（数据库插入失败）</li>
 *   <li>新增健康档案成功（含自动生成预警）</li>
 *   <li>新增健康档案 - 老人不存在</li>
 *   <li>新增健康档案 - 数据库插入失败</li>
 *   <li>验证属性拷贝正确性（BeanUtils.copyProperties）</li>
 * </ul>
 *
 * <p><b>【生活化比喻】</b></p>
 * <p>
 * 新增老人档案就像去医院挂号：
 * 先填写基本信息（姓名、性别、年龄）→ 分配一个病历号（elderId）→ 以后每次体检再添加健康记录。
 * 我们测试的就是确保"挂号"和"添加体检记录"这两个流程能正常运转。
 * </p>
 *
 * @author ZHYL Team
 * @since 2026-06-26
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("新增老人档案功能测试")
class AddElderServiceTest {

    // ==================== Mock 依赖对象 ====================

    @Mock
    private ElderMapper elderMapper;

    @Mock
    private HealthRecordMapper healthRecordMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private HealthAlertService healthAlertService;

    // ==================== 被测对象 ====================

    @InjectMocks
    private ElderServiceImpl elderService;

    // ==================== 正常场景：新增老人档案 ====================

    /**
     * 使用 {@code @Nested} 注解将新增老人档案的测试用例分组
     * <p>
     * 生活化比喻：就像一个文件夹，把相关的测试用例整理在一起，方便查找和维护。
     * </p>
     */
    @Nested
    @DisplayName("新增老人基本档案")
    class AddElderTests {

        /**
         * 测试用例：新增老人档案成功（未指定风险等级，使用默认值LOW）
         *
         * <p><b>【场景描述】</b></p>
         * <p>
         * 新增一位老人档案，没有指定风险等级，系统应自动设置为"LOW"（低风险）。
         * 就像新病人入院，默认归类为"普通"级别。
         * </p>
         */
        @Test
        @DisplayName("新增老人成功 - 未指定风险等级，应默认为LOW")
        void addElder_DefaultRiskLevel_Success() {
            // ---- 准备测试数据 ----
            ElderDTO dto = new ElderDTO();
            dto.setUserId(10L);
            dto.setName("王大爷");
            dto.setGender(1); // 男
            dto.setBirthDate(LocalDate.of(1950, 5, 15));
            dto.setAddress("成都市武侯区");
            dto.setEmergencyContact("王小明 13800000001");
            // 注意：没有设置 riskLevel

            // ---- 配置模拟行为 ----
            // 模拟数据库插入成功（影响1行）
            when(elderMapper.insert(any(Elder.class))).thenAnswer(invocation -> {
                // Answer 用于在模拟调用时执行自定义逻辑
                // 这里我们模拟数据库的自增主键回填行为
                Elder elder = invocation.getArgument(0);
                elder.setElderId(200L); // 模拟数据库自动生成的ID
                return 1;
            });

            // ---- 执行被测方法 ----
            Long elderId = elderService.addElder(dto);

            // ---- 验证结果 ----
            assertNotNull(elderId, "返回的老人ID不应为null");
            assertEquals(200L, elderId, "应返回数据库生成的老人ID");

            // ---- 使用 ArgumentCaptor 验证传入 Mapper 的参数 ----
            // ArgumentCaptor 可以"捕获"传给 Mock 对象的参数，然后检查参数的内容
            // 就像在快递站检查包裹里装的东西对不对
            ArgumentCaptor<Elder> captor = ArgumentCaptor.forClass(Elder.class);
            verify(elderMapper, times(1)).insert(captor.capture());

            Elder insertedElder = captor.getValue();
            assertEquals("王大爷", insertedElder.getName(), "姓名应正确");
            assertEquals(1, insertedElder.getGender(), "性别应正确");
            assertEquals(LocalDate.of(1950, 5, 15), insertedElder.getBirthDate(), "出生日期应正确");
            assertEquals("成都市武侯区", insertedElder.getAddress(), "地址应正确");
            assertEquals("LOW", insertedElder.getRiskLevel(), "未指定风险等级时应默认为LOW");
        }

        /**
         * 测试用例：新增老人档案成功（指定了高风险等级）
         */
        @Test
        @DisplayName("新增老人成功 - 指定风险等级为HIGH，应保持HIGH")
        void addElder_CustomRiskLevel_Success() {
            // ---- 准备测试数据 ----
            ElderDTO dto = new ElderDTO();
            dto.setUserId(11L);
            dto.setName("李奶奶");
            dto.setGender(0); // 女
            dto.setRiskLevel("HIGH"); // 明确指定高风险

            // ---- 配置模拟行为 ----
            when(elderMapper.insert(any(Elder.class))).thenAnswer(invocation -> {
                Elder elder = invocation.getArgument(0);
                elder.setElderId(201L);
                return 1;
            });

            // ---- 执行被测方法 ----
            Long elderId = elderService.addElder(dto);

            // ---- 验证结果 ----
            assertEquals(201L, elderId);

            // 验证风险等级保持了 HIGH（不会被默认值覆盖）
            ArgumentCaptor<Elder> captor = ArgumentCaptor.forClass(Elder.class);
            verify(elderMapper).insert(captor.capture());
            assertEquals("HIGH", captor.getValue().getRiskLevel(),
                    "指定了HIGH风险等级时应保持HIGH");
        }

        /**
         * 测试用例：新增老人档案失败（数据库插入返回0行）
         */
        @Test
        @DisplayName("新增老人失败 - 数据库插入返回0，应抛出BusinessException")
        void addElder_InsertFailed_ThrowsException() {
            // ---- 准备测试数据 ----
            ElderDTO dto = new ElderDTO();
            dto.setUserId(12L);
            dto.setName("赵大爷");

            // ---- 配置模拟行为：插入失败 ----
            when(elderMapper.insert(any(Elder.class))).thenReturn(0);

            // ---- 执行并验证异常 ----
            BusinessException exception = assertThrows(BusinessException.class,
                    () -> elderService.addElder(dto),
                    "数据库插入失败时应抛出 BusinessException");

            assertTrue(exception.getMessage().contains("新增老人档案失败"),
                    "异常消息应包含'新增老人档案失败'");
        }
    }

    // ==================== 正常场景：新增健康档案 ====================

    @Nested
    @DisplayName("新增健康档案")
    class AddHealthRecordTests {

        private Elder testElder;

        @BeforeEach
        void setUp() {
            testElder = new Elder();
            testElder.setElderId(200L);
            testElder.setUserId(10L);
            testElder.setName("王大爷");
            testElder.setGender(1);
            testElder.setRiskLevel("LOW");
        }

        /**
         * 测试用例：新增健康档案成功（含自动生成预警）
         *
         * <p><b>【场景描述】</b></p>
         * <p>
         * 为一位已存在的老人新增健康档案，包含身高、体重、血压、心率、血糖等体检数据。
         * 系统会自动根据体检数据生成健康预警。
         * </p>
         */
        @Test
        @DisplayName("新增健康档案成功 - 体检数据异常时自动生成预警")
        void addHealthRecord_Success_WithAlerts() {
            // ---- 准备测试数据 ----
            HealthRecordDTO dto = new HealthRecordDTO();
            dto.setElderId(200L);
            dto.setHeight(new BigDecimal("170"));      // 身高170cm
            dto.setWeight(new BigDecimal("65"));        // 体重65kg
            dto.setSystolicPressure(150);               // 收缩压偏高！
            dto.setDiastolicPressure(95);               // 舒张压偏高！
            dto.setHeartRate(75);                       // 心率正常
            dto.setBloodSugar(new BigDecimal("5.5"));   // 血糖正常
            dto.setChronicDisease("高血压");

            // ---- 配置模拟行为 ----
            // 老人存在
            when(elderMapper.selectByElderId(200L)).thenReturn(testElder);
            // 健康档案插入成功
            when(healthRecordMapper.insert(any(HealthRecord.class))).thenAnswer(invocation -> {
                HealthRecord record = invocation.getArgument(0);
                record.setRecordId(500L);
                return 1;
            });
            // 自动生成2条预警（血压偏高）
            when(healthAlertService.generateAlertsFromHealthRecord(any(HealthRecord.class))).thenReturn(2);

            // ---- 执行被测方法 ----
            Long recordId = elderService.addHealthRecord(dto);

            // ---- 验证结果 ----
            assertEquals(500L, recordId, "应返回生成的健康档案ID");

            // 验证健康档案插入被调用了1次
            verify(healthRecordMapper, times(1)).insert(any(HealthRecord.class));
            // 验证预警生成被调用了1次
            verify(healthAlertService, times(1)).generateAlertsFromHealthRecord(any(HealthRecord.class));
        }

        /**
         * 测试用例：新增健康档案成功（未设置recordTime，系统自动填充）
         */
        @Test
        @DisplayName("新增健康档案 - 未设置记录时间，系统应自动填充当前时间")
        void addHealthRecord_NullRecordTime_AutoFilled() {
            // ---- 准备测试数据 ----
            HealthRecordDTO dto = new HealthRecordDTO();
            dto.setElderId(200L);
            dto.setHeight(new BigDecimal("165"));
            dto.setWeight(new BigDecimal("60"));
            dto.setRecordTime(null); // 未设置记录时间

            // ---- 配置模拟行为 ----
            when(elderMapper.selectByElderId(200L)).thenReturn(testElder);
            when(healthRecordMapper.insert(any(HealthRecord.class))).thenAnswer(invocation -> {
                HealthRecord record = invocation.getArgument(0);
                record.setRecordId(501L);
                return 1;
            });
            when(healthAlertService.generateAlertsFromHealthRecord(any(HealthRecord.class))).thenReturn(0);

            // ---- 执行被测方法 ----
            Long recordId = elderService.addHealthRecord(dto);

            // ---- 验证结果 ----
            assertEquals(501L, recordId);

            // 验证 recordTime 被自动填充了
            ArgumentCaptor<HealthRecord> captor = ArgumentCaptor.forClass(HealthRecord.class);
            verify(healthRecordMapper).insert(captor.capture());
            assertNotNull(captor.getValue().getRecordTime(),
                    "未设置记录时间时，系统应自动填充当前时间");
        }

        /**
         * 测试用例：老人不存在
         */
        @Test
        @DisplayName("新增健康档案失败 - 老人不存在，应抛出BusinessException")
        void addHealthRecord_ElderNotFound_ThrowsException() {
            // ---- 准备测试数据 ----
            HealthRecordDTO dto = new HealthRecordDTO();
            dto.setElderId(999L); // 不存在的老人ID

            // ---- 配置模拟行为 ----
            when(elderMapper.selectByElderId(999L)).thenReturn(null);

            // ---- 执行并验证异常 ----
            BusinessException exception = assertThrows(BusinessException.class,
                    () -> elderService.addHealthRecord(dto),
                    "老人不存在时应抛出 BusinessException");

            assertTrue(exception.getMessage().contains("老人档案不存在"),
                    "异常消息应包含'老人档案不存在'");

            // 老人不存在时，不应该插入健康档案
            verify(healthRecordMapper, never()).insert(any(HealthRecord.class));
        }

        /**
         * 测试用例：数据库插入健康档案失败
         */
        @Test
        @DisplayName("新增健康档案失败 - 数据库插入返回0，应抛出BusinessException")
        void addHealthRecord_InsertFailed_ThrowsException() {
            // ---- 准备测试数据 ----
            HealthRecordDTO dto = new HealthRecordDTO();
            dto.setElderId(200L);
            dto.setHeight(new BigDecimal("170"));

            // ---- 配置模拟行为 ----
            when(elderMapper.selectByElderId(200L)).thenReturn(testElder);
            when(healthRecordMapper.insert(any(HealthRecord.class))).thenReturn(0); // 插入失败

            // ---- 执行并验证异常 ----
            assertThrows(BusinessException.class,
                    () -> elderService.addHealthRecord(dto),
                    "数据库插入失败时应抛出 BusinessException");
        }

        /**
         * 测试用例：新增健康档案成功但没有生成预警
         *
         * <p><b>【场景描述】</b></p>
         * <p>
         * 体检数据全部正常，不触发任何健康预警。
         * </p>
         */
        @Test
        @DisplayName("新增健康档案成功 - 体检数据正常，无预警生成")
        void addHealthRecord_Success_NoAlerts() {
            // ---- 准备测试数据 ----
            HealthRecordDTO dto = new HealthRecordDTO();
            dto.setElderId(200L);
            dto.setHeight(new BigDecimal("170"));
            dto.setWeight(new BigDecimal("65"));
            dto.setSystolicPressure(120);               // 正常
            dto.setDiastolicPressure(80);               // 正常
            dto.setHeartRate(72);                       // 正常
            dto.setBloodSugar(new BigDecimal("5.0"));   // 正常

            // ---- 配置模拟行为 ----
            when(elderMapper.selectByElderId(200L)).thenReturn(testElder);
            when(healthRecordMapper.insert(any(HealthRecord.class))).thenAnswer(invocation -> {
                HealthRecord record = invocation.getArgument(0);
                record.setRecordId(502L);
                return 1;
            });
            // 体检数据正常，不生成预警
            when(healthAlertService.generateAlertsFromHealthRecord(any(HealthRecord.class))).thenReturn(0);

            // ---- 执行被测方法 ----
            Long recordId = elderService.addHealthRecord(dto);

            // ---- 验证结果 ----
            assertEquals(502L, recordId);
            // 虽然调用了预警生成方法，但返回值为0（没有生成预警）
            verify(healthAlertService, times(1)).generateAlertsFromHealthRecord(any(HealthRecord.class));
        }
    }

    // ==================== 随堂练习题 ====================
    // 1. 在 addElder_DefaultRiskLevel_Success 测试中，为什么用 ArgumentCaptor 而不是直接用 verify？
    //    ArgumentCaptor 和普通 verify 的区别是什么？
    //
    // 2. 如果 addElder 方法中 BeanUtils.copyProperties 没有正确拷贝某个字段，
    //    测试能发现这个问题吗？为什么？提示：想想 ArgumentCaptor 能捕获到什么数据。
}
