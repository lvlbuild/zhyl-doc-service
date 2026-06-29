package com.cdut.zhyldocservice.service;

import com.cdut.zhyldocservice.dto.ElderDTO;
import com.cdut.zhyldocservice.dto.ElderQueryDTO;
import com.cdut.zhyldocservice.dto.HealthRecordDTO;
import com.cdut.zhyldocservice.entity.Elder;
import com.cdut.zhyldocservice.entity.HealthRecord;
import com.cdut.zhyldocservice.entity.User;
import com.cdut.zhyldocservice.exception.BusinessException;
import com.cdut.zhyldocservice.mapper.ElderMapper;
import com.cdut.zhyldocservice.mapper.HealthRecordMapper;
import com.cdut.zhyldocservice.mapper.UserMapper;
import com.cdut.zhyldocservice.service.impl.ElderServiceImpl;
import com.cdut.zhyldocservice.vo.ElderVO;
import com.cdut.zhyldocservice.vo.HealthRecordVO;
import com.cdut.zhyldocservice.vo.PageResult;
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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 编辑/查询老人档案功能 - 单元测试类
 *
 * <p><b>【测试目标】</b></p>
 * <p>
 * 针对以下编辑和查询功能进行全面测试：
 * <ul>
 *   <li>{@link ElderServiceImpl#updateElder(ElderDTO)} - 编辑老人档案</li>
 *   <li>{@link ElderServiceImpl#getElderDetail(Long)} - 查询老人档案详情</li>
 *   <li>{@link ElderServiceImpl#getElderPage(ElderQueryDTO)} - 分页查询老人列表</li>
 *   <li>{@link ElderServiceImpl#updateHealthRecord(HealthRecordDTO)} - 编辑健康档案</li>
 *   <li>{@link ElderServiceImpl#getHealthRecordDetail(Long)} - 查询健康档案详情</li>
 *   <li>{@link ElderServiceImpl#getHealthRecordTimeline(Long)} - 查询健康档案时间轴</li>
 *   <li>{@link ElderServiceImpl#updateRiskLevel(Long, String)} - 更新风险等级</li>
 *   <li>{@link ElderServiceImpl#updateEmergencyContact(Long, String)} - 更新紧急联系人</li>
 * </ul>
 * </p>
 *
 * <p><b>【测试策略】</b></p>
 * <p>
 * 使用 {@code @Nested} 按功能分组，每个子测试类专注测试一个功能点。
 * 模拟所有 Mapper 依赖，隔离测试 Service 层业务逻辑。
 * </p>
 *
 * @author ZHYL Team
 * @since 2026-06-26
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("编辑/查询老人档案功能测试")
class ElderQueryServiceTest {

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

    // ==================== 测试数据 ====================

    private Elder testElder;
    private User testUser;

    @BeforeEach
    void setUp() {
        // 构造测试用老人对象
        testElder = new Elder();
        testElder.setElderId(200L);
        testElder.setUserId(10L);
        testElder.setName("王大爷");
        testElder.setGender(1); // 男
        testElder.setBirthDate(LocalDate.of(1950, 5, 15));
        testElder.setAddress("成都市武侯区");
        testElder.setEmergencyContact("王小明 13800000001");
        testElder.setRiskLevel("LOW");

        // 构造测试用用户对象
        testUser = new User();
        testUser.setUserId(10L);
        testUser.setUsername("wang_elder");
        testUser.setPhone("13800138000");
        testUser.setRole("ELDER");
        testUser.setStatus(1);
    }

    // ==================== 编辑老人档案测试 ====================

    @Nested
    @DisplayName("编辑老人档案")
    class UpdateElderTests {

        /**
         * 测试用例：编辑老人档案成功
         */
        @Test
        @DisplayName("编辑老人档案成功 - 老人存在，应返回true")
        void updateElder_Success() {
            // ---- 准备测试数据 ----
            ElderDTO dto = new ElderDTO();
            dto.setElderId(200L);
            dto.setName("王大爷（更新）");
            dto.setAddress("成都市锦江区");
            dto.setRiskLevel("MEDIUM");

            // ---- 配置模拟行为 ----
            when(elderMapper.selectByElderId(200L)).thenReturn(testElder);
            when(elderMapper.update(any(Elder.class))).thenReturn(1);

            // ---- 执行被测方法 ----
            boolean result = elderService.updateElder(dto);

            // ---- 验证结果 ----
            assertTrue(result, "编辑成功应返回true");

            // 验证更新方法的参数
            ArgumentCaptor<Elder> captor = ArgumentCaptor.forClass(Elder.class);
            verify(elderMapper).update(captor.capture());
            assertEquals(200L, captor.getValue().getElderId(), "更新时应传入正确的elderId");
        }

        /**
         * 测试用例：编辑不存在的老人档案
         */
        @Test
        @DisplayName("编辑老人档案失败 - 老人不存在，应抛出BusinessException")
        void updateElder_ElderNotFound_ThrowsException() {
            // ---- 准备测试数据 ----
            ElderDTO dto = new ElderDTO();
            dto.setElderId(999L);
            dto.setName("不存在的人");

            // ---- 配置模拟行为 ----
            when(elderMapper.selectByElderId(999L)).thenReturn(null);

            // ---- 执行并验证异常 ----
            BusinessException exception = assertThrows(BusinessException.class,
                    () -> elderService.updateElder(dto));

            assertTrue(exception.getMessage().contains("老人档案不存在"));
            // 老人不存在时，不应该执行更新
            verify(elderMapper, never()).update(any(Elder.class));
        }

        /**
         * 测试用例：数据库更新失败
         */
        @Test
        @DisplayName("编辑老人档案失败 - 数据库更新返回0，应抛出BusinessException")
        void updateElder_UpdateFailed_ThrowsException() {
            ElderDTO dto = new ElderDTO();
            dto.setElderId(200L);
            dto.setName("更新名字");

            when(elderMapper.selectByElderId(200L)).thenReturn(testElder);
            when(elderMapper.update(any(Elder.class))).thenReturn(0);

            assertThrows(BusinessException.class, () -> elderService.updateElder(dto));
        }
    }

    // ==================== 查询老人档案详情测试 ====================

    @Nested
    @DisplayName("查询老人档案详情")
    class GetElderDetailTests {

        /**
         * 测试用例：查询老人详情成功（有最新健康档案）
         */
        @Test
        @DisplayName("查询老人详情成功 - 有最新健康档案，应返回完整信息")
        void getElderDetail_WithLatestRecord_Success() {
            // ---- 配置模拟行为 ----
            when(elderMapper.selectByElderId(200L)).thenReturn(testElder);
            // 有最新健康档案
            HealthRecord latestRecord = new HealthRecord();
            latestRecord.setRecordId(500L);
            latestRecord.setElderId(200L);
            when(healthRecordMapper.selectLatestByElderId(200L)).thenReturn(latestRecord);
            // 查询关联的用户信息
            when(userMapper.selectByUserId(10L)).thenReturn(testUser);

            // ---- 执行被测方法 ----
            ElderVO elderVO = elderService.getElderDetail(200L);

            // ---- 验证结果 ----
            assertNotNull(elderVO, "返回的 ElderVO 不应为null");
            assertEquals(200L, elderVO.getElderId(), "老人ID应正确");
            assertEquals("王大爷", elderVO.getName(), "姓名应正确");
            assertEquals("男", elderVO.getGenderDesc(), "性别描述应为'男'");
            assertNotNull(elderVO.getAge(), "应计算年龄");
            assertEquals("低风险", elderVO.getRiskLevelDesc(), "风险等级描述应为'低风险'");
            assertEquals(500L, elderVO.getLatestRecordId(), "最新健康档案ID应为500");
            assertEquals("13800138000", elderVO.getPhone(), "手机号应来自关联的用户表");
        }

        /**
         * 测试用例：查询老人详情成功（没有健康档案）
         */
        @Test
        @DisplayName("查询老人详情 - 无健康档案时，latestRecordId应为null")
        void getElderDetail_NoHealthRecord_Success() {
            when(elderMapper.selectByElderId(200L)).thenReturn(testElder);
            when(healthRecordMapper.selectLatestByElderId(200L)).thenReturn(null);
            when(userMapper.selectByUserId(10L)).thenReturn(testUser);

            ElderVO elderVO = elderService.getElderDetail(200L);

            assertNotNull(elderVO);
            assertNull(elderVO.getLatestRecordId(), "无健康档案时，latestRecordId应为null");
        }

        /**
         * 测试用例：查询不存在的老人
         */
        @Test
        @DisplayName("查询老人详情失败 - 老人不存在，应抛出BusinessException")
        void getElderDetail_ElderNotFound_ThrowsException() {
            when(elderMapper.selectByElderId(999L)).thenReturn(null);

            assertThrows(BusinessException.class, () -> elderService.getElderDetail(999L));
        }

        /**
         * 测试用例：验证女性老人的性别描述
         */
        @Test
        @DisplayName("查询女性老人 - 性别描述应为'女'")
        void getElderDetail_Female_GenderDescCorrect() {
            Elder femaleElder = new Elder();
            femaleElder.setElderId(201L);
            femaleElder.setUserId(11L);
            femaleElder.setName("李奶奶");
            femaleElder.setGender(0); // 女
            femaleElder.setBirthDate(LocalDate.of(1945, 3, 8));
            femaleElder.setRiskLevel("HIGH");

            when(elderMapper.selectByElderId(201L)).thenReturn(femaleElder);
            when(healthRecordMapper.selectLatestByElderId(201L)).thenReturn(null);
            when(userMapper.selectByUserId(11L)).thenReturn(null);

            ElderVO elderVO = elderService.getElderDetail(201L);

            assertEquals("女", elderVO.getGenderDesc(), "性别为0时描述应为'女'");
            assertEquals("高风险", elderVO.getRiskLevelDesc(), "风险等级HIGH描述应为'高风险'");
        }
    }

    // ==================== 分页查询老人列表测试 ====================

    @Nested
    @DisplayName("分页查询老人列表")
    class GetElderPageTests {

        /**
         * 测试用例：分页查询成功（有数据）
         */
        @Test
        @DisplayName("分页查询成功 - 有数据，应返回正确的分页结果")
        void getElderPage_WithData_Success() {
            // ---- 准备查询参数 ----
            ElderQueryDTO queryDTO = new ElderQueryDTO();
            queryDTO.setPageNum(1);
            queryDTO.setPageSize(10);
            queryDTO.setName("王");
            queryDTO.setRiskLevel("LOW");

            // ---- 配置模拟行为 ----
            when(elderMapper.countByCondition("王", null, "LOW", null)).thenReturn(2);
            when(elderMapper.selectByCondition("王", null, "LOW", null, 0, 10))
                    .thenReturn(Arrays.asList(testElder, testElder));
            when(userMapper.selectByUserId(10L)).thenReturn(testUser);

            // ---- 执行被测方法 ----
            PageResult<ElderVO> pageResult = elderService.getElderPage(queryDTO);

            // ---- 验证结果 ----
            assertNotNull(pageResult, "分页结果不应为null");
            assertEquals(2L, pageResult.getTotal(), "总记录数应为2");
            assertEquals(1, pageResult.getPageNum(), "当前页码应为1");
            assertEquals(10, pageResult.getPageSize(), "每页数量应为10");
            assertEquals(2, pageResult.getList().size(), "列表应有2条数据");
        }

        /**
         * 测试用例：分页查询成功（无数据）
         */
        @Test
        @DisplayName("分页查询 - 无匹配数据，应返回空列表")
        void getElderPage_NoData_EmptyList() {
            ElderQueryDTO queryDTO = new ElderQueryDTO();
            queryDTO.setPageNum(1);
            queryDTO.setPageSize(10);
            queryDTO.setName("不存在的名字");

            when(elderMapper.countByCondition("不存在的名字", null, null, null)).thenReturn(0);
            when(elderMapper.selectByCondition("不存在的名字", null, null, null, 0, 10))
                    .thenReturn(Collections.emptyList());

            PageResult<ElderVO> pageResult = elderService.getElderPage(queryDTO);

            assertEquals(0L, pageResult.getTotal(), "无数据时总数应为0");
            assertTrue(pageResult.getList().isEmpty(), "无数据时列表应为空");
        }

        /**
         * 测试用例：验证分页偏移量计算正确
         *
         * <p><b>【易错点】</b></p>
         * <p>
         * 偏移量 = (页码 - 1) * 每页数量。
         * 第2页、每页5条 → 偏移量 = (2-1) * 5 = 5。
         * 就像翻书：第1页从第0行开始，第2页从第5行开始。
         * </p>
         */
        @Test
        @DisplayName("分页查询 - 第2页偏移量计算应正确")
        void getElderPage_OffsetCalculation() {
            ElderQueryDTO queryDTO = new ElderQueryDTO();
            queryDTO.setPageNum(2);  // 第2页
            queryDTO.setPageSize(5); // 每页5条

            when(elderMapper.countByCondition(null, null, null, null)).thenReturn(12);
            when(elderMapper.selectByCondition(null, null, null, null, 5, 5))
                    .thenReturn(Collections.singletonList(testElder));
            when(userMapper.selectByUserId(10L)).thenReturn(testUser);

            elderService.getElderPage(queryDTO);

            // 验证传入 Mapper 的偏移量为 5（第2页的偏移量 = (2-1)*5 = 5）
            verify(elderMapper).selectByCondition(null, null, null, null, 5, 5);
        }
    }

    // ==================== 编辑健康档案测试 ====================

    @Nested
    @DisplayName("编辑健康档案")
    class UpdateHealthRecordTests {

        /**
         * 测试用例：编辑健康档案成功
         */
        @Test
        @DisplayName("编辑健康档案成功 - 档案存在，应返回true")
        void updateHealthRecord_Success() {
            HealthRecordDTO dto = new HealthRecordDTO();
            dto.setRecordId(500L);
            dto.setElderId(200L);
            dto.setSystolicPressure(130);
            dto.setDiastolicPressure(85);

            HealthRecord existingRecord = new HealthRecord();
            existingRecord.setRecordId(500L);
            existingRecord.setElderId(200L);

            when(healthRecordMapper.selectByRecordId(500L)).thenReturn(existingRecord);
            when(healthRecordMapper.update(any(HealthRecord.class))).thenReturn(1);

            boolean result = elderService.updateHealthRecord(dto);

            assertTrue(result, "编辑健康档案应返回true");
            verify(healthRecordMapper, times(1)).update(any(HealthRecord.class));
        }

        /**
         * 测试用例：编辑不存在的健康档案
         */
        @Test
        @DisplayName("编辑健康档案失败 - 档案不存在，应抛出BusinessException")
        void updateHealthRecord_RecordNotFound_ThrowsException() {
            HealthRecordDTO dto = new HealthRecordDTO();
            dto.setRecordId(999L);
            dto.setElderId(200L);

            when(healthRecordMapper.selectByRecordId(999L)).thenReturn(null);

            assertThrows(BusinessException.class, () -> elderService.updateHealthRecord(dto));
            verify(healthRecordMapper, never()).update(any(HealthRecord.class));
        }
    }

    // ==================== 查询健康档案详情测试 ====================

    @Nested
    @DisplayName("查询健康档案详情")
    class GetHealthRecordDetailTests {

        /**
         * 测试用例：查询健康档案详情成功（血压偏高、心率正常、血糖正常）
         *
         * <p><b>【场景描述】</b></p>
         * <p>
         * 体检数据中血压偏高（150/95），心率和血糖正常。
         * 系统应自动评估各项指标状态，并标记异常指标。
         * </p>
         */
        @Test
        @DisplayName("查询健康档案详情 - 血压偏高，应标记异常指标")
        void getHealthRecordDetail_HighBloodPressure_AbnormalIndicator() {
            // ---- 配置模拟数据 ----
            HealthRecord record = new HealthRecord();
            record.setRecordId(500L);
            record.setElderId(200L);
            record.setHeight(new BigDecimal("170"));
            record.setWeight(new BigDecimal("65"));
            record.setSystolicPressure(150);     // 偏高
            record.setDiastolicPressure(95);     // 偏高
            record.setHeartRate(72);             // 正常
            record.setBloodSugar(new BigDecimal("5.0")); // 正常

            when(healthRecordMapper.selectByRecordId(500L)).thenReturn(record);
            when(elderMapper.selectByElderId(200L)).thenReturn(testElder);

            // ---- 执行被测方法 ----
            HealthRecordVO vo = elderService.getHealthRecordDetail(500L);

            // ---- 验证结果 ----
            assertNotNull(vo);
            assertEquals("偏高", vo.getBloodPressureStatus(), "血压150/95应评估为'偏高'");
            assertEquals("正常", vo.getHeartRateStatus(), "心率72应评估为'正常'");
            assertEquals("正常", vo.getBloodSugarStatus(), "血糖5.0应评估为'正常'");
            assertTrue(vo.getAbnormalIndicators().contains("血压异常"),
                    "异常指标列表应包含'血压异常'");
            assertFalse(vo.getAbnormalIndicators().contains("心率异常"),
                    "异常指标列表不应包含'心率异常'");
            assertEquals("王大爷", vo.getElderName(), "应关联查询老人姓名");
        }

        /**
         * 测试用例：查询不存在的健康档案
         */
        @Test
        @DisplayName("查询健康档案详情失败 - 档案不存在")
        void getHealthRecordDetail_RecordNotFound_ThrowsException() {
            when(healthRecordMapper.selectByRecordId(999L)).thenReturn(null);

            assertThrows(BusinessException.class, () -> elderService.getHealthRecordDetail(999L));
        }
    }

    // ==================== 查询健康档案时间轴测试 ====================

    @Nested
    @DisplayName("查询健康档案时间轴")
    class GetHealthRecordTimelineTests {

        /**
         * 测试用例：查询时间轴成功（有多条记录）
         */
        @Test
        @DisplayName("查询时间轴成功 - 老人有多条健康档案")
        void getHealthRecordTimeline_MultipleRecords() {
            HealthRecord record1 = new HealthRecord();
            record1.setRecordId(500L);
            record1.setElderId(200L);
            record1.setHeartRate(72);
            record1.setRecordTime(LocalDateTime.of(2026, 6, 1, 10, 0));

            HealthRecord record2 = new HealthRecord();
            record2.setRecordId(501L);
            record2.setElderId(200L);
            record2.setHeartRate(80);
            record2.setRecordTime(LocalDateTime.of(2026, 6, 15, 10, 0));

            when(elderMapper.selectByElderId(200L)).thenReturn(testElder);
            when(healthRecordMapper.selectByElderId(200L)).thenReturn(Arrays.asList(record1, record2));
            when(elderMapper.selectByElderId(200L)).thenReturn(testElder);

            List<HealthRecordVO> timeline = elderService.getHealthRecordTimeline(200L);

            assertNotNull(timeline);
            assertEquals(2, timeline.size(), "时间轴应有2条记录");
        }

        /**
         * 测试用例：老人不存在
         */
        @Test
        @DisplayName("查询时间轴失败 - 老人不存在")
        void getHealthRecordTimeline_ElderNotFound_ThrowsException() {
            when(elderMapper.selectByElderId(999L)).thenReturn(null);

            assertThrows(BusinessException.class, () -> elderService.getHealthRecordTimeline(999L));
        }

        /**
         * 测试用例：老人存在但没有健康档案
         */
        @Test
        @DisplayName("查询时间轴 - 老人存在但无健康档案，应返回空列表")
        void getHealthRecordTimeline_NoRecords_EmptyList() {
            when(elderMapper.selectByElderId(200L)).thenReturn(testElder);
            when(healthRecordMapper.selectByElderId(200L)).thenReturn(Collections.emptyList());

            List<HealthRecordVO> timeline = elderService.getHealthRecordTimeline(200L);

            assertNotNull(timeline);
            assertTrue(timeline.isEmpty(), "无健康档案时应返回空列表");
        }
    }

    // ==================== 更新风险等级测试 ====================

    @Nested
    @DisplayName("更新老人风险等级")
    class UpdateRiskLevelTests {

        @Test
        @DisplayName("更新风险等级成功 - LOW，应返回true")
        void updateRiskLevel_Success() {
            when(elderMapper.selectByElderId(200L)).thenReturn(testElder);
            when(elderMapper.update(any(Elder.class))).thenReturn(1);

            boolean result = elderService.updateRiskLevel(200L, "LOW");

            assertTrue(result);
            ArgumentCaptor<Elder> captor = ArgumentCaptor.forClass(Elder.class);
            verify(elderMapper).update(captor.capture());
            assertEquals("LOW", captor.getValue().getRiskLevel());
        }

        @Test
        @DisplayName("更新风险等级成功 - MEDIUM")
        void updateRiskLevel_Medium_Success() {
            when(elderMapper.selectByElderId(200L)).thenReturn(testElder);
            when(elderMapper.update(any(Elder.class))).thenReturn(1);

            assertTrue(elderService.updateRiskLevel(200L, "MEDIUM"));
        }

        @Test
        @DisplayName("更新风险等级成功 - HIGH")
        void updateRiskLevel_High_Success() {
            when(elderMapper.selectByElderId(200L)).thenReturn(testElder);
            when(elderMapper.update(any(Elder.class))).thenReturn(1);

            assertTrue(elderService.updateRiskLevel(200L, "HIGH"));
        }

        @Test
        @DisplayName("更新风险等级失败 - 无效等级，应抛出BusinessException")
        void updateRiskLevel_InvalidLevel_ThrowsException() {
            when(elderMapper.selectByElderId(200L)).thenReturn(testElder);

            BusinessException exception = assertThrows(BusinessException.class,
                    () -> elderService.updateRiskLevel(200L, "INVALID"));

            assertTrue(exception.getMessage().contains("无效的风险等级"));
            verify(elderMapper, never()).update(any(Elder.class));
        }

        @Test
        @DisplayName("更新风险等级失败 - 老人不存在")
        void updateRiskLevel_ElderNotFound_ThrowsException() {
            when(elderMapper.selectByElderId(999L)).thenReturn(null);

            assertThrows(BusinessException.class, () -> elderService.updateRiskLevel(999L, "LOW"));
        }
    }

    // ==================== 更新紧急联系人测试 ====================

    @Nested
    @DisplayName("更新紧急联系人")
    class UpdateEmergencyContactTests {

        @Test
        @DisplayName("更新紧急联系人成功")
        void updateEmergencyContact_Success() {
            when(elderMapper.selectByElderId(200L)).thenReturn(testElder);
            when(elderMapper.update(any(Elder.class))).thenReturn(1);

            boolean result = elderService.updateEmergencyContact(200L, "李小红 13900000002");

            assertTrue(result, "更新紧急联系人应返回true");

            ArgumentCaptor<Elder> captor = ArgumentCaptor.forClass(Elder.class);
            verify(elderMapper).update(captor.capture());
            assertEquals("李小红 13900000002", captor.getValue().getEmergencyContact(),
                    "紧急联系人应更新为新值");
        }

        @Test
        @DisplayName("更新紧急联系人失败 - 老人不存在")
        void updateEmergencyContact_ElderNotFound_ThrowsException() {
            when(elderMapper.selectByElderId(999L)).thenReturn(null);

            assertThrows(BusinessException.class,
                    () -> elderService.updateEmergencyContact(999L, "新联系人"));
        }

        @Test
        @DisplayName("更新紧急联系人失败 - 数据库更新返回0")
        void updateEmergencyContact_UpdateFailed_ThrowsException() {
            when(elderMapper.selectByElderId(200L)).thenReturn(testElder);
            when(elderMapper.update(any(Elder.class))).thenReturn(0);

            assertThrows(BusinessException.class,
                    () -> elderService.updateEmergencyContact(200L, "新联系人"));
        }
    }

    // ==================== 随堂练习题 ====================
    // 1. 在 getElderDetail 测试中，为什么要同时模拟 elderMapper 和 userMapper？
    //    如果只模拟 elderMapper，测试会怎样？
    //
    // 2. 在分页查询的偏移量测试中，如果 pageSize=20、pageNum=3，
    //    偏移量应该是多少？请写出对应的 verify 语句。
}
