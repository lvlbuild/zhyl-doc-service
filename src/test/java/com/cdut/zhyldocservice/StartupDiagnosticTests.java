package com.cdut.zhyldocservice;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.io.File;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

/**
 * 项目启动诊断测试类
 *
 * <p><b>【设计目的】</b></p>
 * <p>
 * 当项目启动卡在启动阶段（表现为控制台一直输出 HikariCP 的 DEBUG 日志，
 * 但始终看不到 "Started ZhylDocServiceApplication in X.XXX seconds" 的启动成功消息）时，
 * 可以通过运行本测试类中的各个测试方法，逐一排查可能的阻塞原因。
 * </p>
 *
 * <p><b>【覆盖的排查场景】</b></p>
 * <ol>
 *   <li>MySQL 数据库连接 —— 数据库服务是否启动、端口是否可达、账号密码是否正确</li>
 *   <li>HikariCP 连接池 —— 连接池是否能正常初始化、最小连接数是否满足</li>
 *   <li>SQL 初始化脚本 —— schema.sql / data.sql 是否有语法错误或死锁</li>
 *   <li>Redis 连接 —— Redis 服务是否启动、端口是否可达、连接池是否正常</li>
 *   <li>文件系统 —— 文件上传目录是否存在、是否有读写权限</li>
 *   <li>端口占用 —— 8080 端口是否被其他程序占用</li>
 *   <li>Spring 上下文 —— 所有 Bean 是否能正常创建和注入</li>
 * </ol>
 *
 * <p><b>【使用方法】</b></p>
 * <p>
 * 在 IDE 中右键运行单个测试方法，或在终端执行：
 * <pre>
 *   mvn test -Dtest=StartupDiagnosticTests#test01_mysqlConnection
 * </pre>
 * 也可以使用 {@code @TestOrder} 注解按顺序逐个运行（编号越小优先级越高）。
 * 建议从 test01 开始，哪个测试失败就重点排查对应组件。
 * </p>
 *
 * <p><b>【生活化比喻】</b></p>
 * <p>
 * 就像汽车启动不了时，修车师傅会逐一检查：电瓶有没有电？油路通不通？
 * 火花塞好不好？启动马达转不转？本测试类就是"修车师傅的检查清单"，
 * 帮你逐项排除 Spring Boot 启动卡住的各种可能原因。
 * </p>
 *
 * @author ZHYL Team
 * @since 2026-06-23
 */
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("项目启动诊断测试 —— 逐一排查启动卡住的原因")
class StartupDiagnosticTests {

    /**
     * Spring 自动注入的数据源（HikariCP 连接池）
     * <p>
     * 如果数据源创建失败（如数据库连接不上），Spring 上下文加载时就会报错，
     * 本测试类的所有测试方法都无法执行。
     * </p>
     */
    @Autowired
    private DataSource dataSource;

    /**
     * Spring 自动注入的 Redis 操作模板
     * <p>
     * 如果 Redis 连接失败（如 Redis 服务未启动），注入此 Bean 时可能会阻塞或报错。
     * </p>
     */
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * Spring 自动注入的 JDBC 模板（用于直接执行 SQL 语句）
     */
    @Autowired
    private JdbcTemplate jdbcTemplate;

    // ==================== 从配置文件中读取的值，用于对比验证 ====================

    /** 数据库连接 URL（来自 application-dev.yml 的 spring.datasource.url） */
    @Value("${spring.datasource.url}")
    private String dbUrl;

    /** 数据库用户名（来自 application-dev.yml 的 spring.datasource.username） */
    @Value("${spring.datasource.username}")
    private String dbUsername;

    /** Redis 主机地址（来自 application-dev.yml 的 spring.data.redis.host） */
    @Value("${spring.data.redis.host}")
    private String redisHost;

    /** Redis 端口号（来自 application-dev.yml 的 spring.data.redis.port） */
    @Value("${spring.data.redis.port}")
    private int redisPort;

    /** 应用服务端口号（来自 application.yml 的 server.port） */
    @Value("${server.port}")
    private int serverPort;

    /** 文件上传路径（来自 application.yml 的 file.upload.path） */
    @Value("${file.upload.path}")
    private String uploadPath;

    // =========================================================================
    // 诊断测试 01：MySQL 数据库连接诊断
    // =========================================================================

    /**
     * 【诊断项 01】MySQL 数据库连接诊断
     *
     * <p><b>【排查什么】</b></p>
     * <p>
     * 检查 MySQL 数据库服务是否启动、端口（默认 3306）是否可达、
     * 配置文件中的用户名密码是否正确、目标数据库是否存在。
     * </p>
     *
     * <p><b>【为什么会导致启动卡住】</b></p>
     * <p>
     * Spring Boot 启动时，HikariCP 连接池会尝试连接数据库。
     * 如果数据库服务未启动或网络不通，连接池会在 connection-timeout（默认 30 秒）内反复重试。
     * 如果配置了较大的超时时间，就会表现为"启动卡住"。
     * </p>
     *
     * <p><b>【常见错误】</b></p>
     * <ul>
     *   <li>MySQL 服务未启动 → 在 PowerShell 中执行 {@code Get-Service MySQL*} 查看状态</li>
     *   <li>端口被占用或错误 → 检查配置文件中的 URL 端口是否为 3306</li>
     *   <li>用户名/密码错误 → 检查 application-dev.yml 中的 username 和 password</li>
     *   <li>数据库不存在 → 需要先手动创建数据库，或依赖 schema.sql 的 CREATE DATABASE</li>
     * </ul>
     */
    @Test
    @Order(1)
    @DisplayName("01 - MySQL 数据库连接诊断")
    void test01_mysqlConnection() throws Exception {
        System.out.println("========================================");
        System.out.println("【诊断项 01】MySQL 数据库连接诊断");
        System.out.println("========================================");

        // 1. 打印配置文件中读取到的数据库连接信息（脱敏显示）
        System.out.println("[配置信息]");
        System.out.println("  数据库 URL: " + dbUrl);
        System.out.println("  数据库用户名: " + dbUsername);
        System.out.println("  密码: ****（已脱敏）");

        // 2. 尝试获取数据库连接
        // 如果这里抛出异常，说明数据库连接有问题
        try (Connection connection = dataSource.getConnection()) {
            System.out.println("\n[连接状态] ✓ 数据库连接成功！");

            // 3. 获取数据库元数据信息
            DatabaseMetaData metaData = connection.getMetaData();
            System.out.println("\n[数据库信息]");
            System.out.println("  数据库产品: " + metaData.getDatabaseProductName());
            System.out.println("  数据库版本: " + metaData.getDatabaseProductVersion());
            System.out.println("  JDBC 驱动: " + metaData.getDriverName());
            System.out.println("  JDBC 驱动版本: " + metaData.getDriverVersion());

            // 4. 检查当前连接的数据库名称是否正确
            String catalog = connection.getCatalog();
            System.out.println("  当前数据库: " + catalog);
            if (!"zhyl_doc_service".equals(catalog)) {
                System.out.println("  ⚠ 警告: 当前数据库名称不是 'zhyl_doc_service'，请检查配置！");
            } else {
                System.out.println("  ✓ 数据库名称正确");
            }

            // 5. 列出数据库中的所有表
            System.out.println("\n[数据库表列表]");
            ResultSet tables = metaData.getTables(catalog, null, "%", new String[]{"TABLE"});
            int tableCount = 0;
            while (tables.next()) {
                tableCount++;
                System.out.println("  " + tableCount + ". " + tables.getString("TABLE_NAME"));
            }
            tables.close();
            System.out.println("  共 " + tableCount + " 张表");

            if (tableCount == 0) {
                System.out.println("  ⚠ 警告: 数据库中没有表！请检查 schema.sql 是否正常执行。");
            }
        } catch (Exception e) {
            System.out.println("\n[连接状态] ✗ 数据库连接失败！");
            System.out.println("  错误信息: " + e.getMessage());
            System.out.println("\n[排查建议]");
            System.out.println("  1. 检查 MySQL 服务是否启动: PowerShell 执行 Get-Service MySQL*");
            System.out.println("  2. 检查端口 3306 是否被占用: PowerShell 执行 netstat -ano | findstr 3306");
            System.out.println("  3. 检查用户名密码是否正确: 尝试用命令行 mysql -u root -p 登录");
            System.out.println("  4. 检查数据库是否存在: 登录后执行 SHOW DATABASES;");
            throw e;
        }
    }

    // =========================================================================
    // 诊断测试 02：HikariCP 连接池状态诊断
    // =========================================================================

    /**
     * 【诊断项 02】HikariCP 连接池状态诊断
     *
     * <p><b>【排查什么】</b></p>
     * <p>
     * 检查 HikariCP 连接池是否正常初始化、当前活跃连接数、空闲连接数、
     * 是否达到最大连接数上限等。
     * </p>
     *
     * <p><b>【为什么会导致启动卡住】</b></p>
     * <p>
     * 如果连接池配置不合理（如 minimum-idle 设置过大，但数据库允许的并发连接有限），
     * 连接池初始化时可能会等待可用连接，导致启动缓慢。
     * </p>
     */
    @Test
    @Order(2)
    @DisplayName("02 - HikariCP 连接池状态诊断")
    void test02_hikariConnectionPool() throws Exception {
        System.out.println("========================================");
        System.out.println("【诊断项 02】HikariCP 连接池状态诊断");
        System.out.println("========================================");

        // 检查 DataSource 的实际类型是否为 HikariCP
        System.out.println("[连接池类型] " + dataSource.getClass().getName());

        if (dataSource instanceof com.zaxxer.hikari.HikariDataSource hikariDS) {
            // 打印 HikariCP 的关键配置参数
            System.out.println("\n[连接池配置]");
            System.out.println("  池名称: " + hikariDS.getPoolName());
            System.out.println("  最小空闲连接数: " + hikariDS.getMinimumIdle());
            System.out.println("  最大连接池大小: " + hikariDS.getMaximumPoolSize());
            System.out.println("  连接超时时间: " + hikariDS.getConnectionTimeout() + "ms");
            System.out.println("  空闲超时时间: " + hikariDS.getIdleTimeout() + "ms");
            System.out.println("  最大生命周期: " + hikariDS.getMaxLifetime() + "ms");

            // 尝试获取连接来验证连接池是否正常工作
            try (Connection conn = hikariDS.getConnection()) {
                System.out.println("\n[连接池状态] ✓ 连接池工作正常，可以获取连接！");

                // 通过 SQL 查询当前连接信息
                try (Statement stmt = conn.createStatement()) {
                    ResultSet rs = stmt.executeQuery("SELECT CURRENT_USER(), CONNECTION_ID()");
                    if (rs.next()) {
                        System.out.println("  当前数据库用户: " + rs.getString(1));
                        System.out.println("  连接 ID: " + rs.getString(2));
                    }
                    rs.close();
                }
            }
        } else {
            System.out.println("  ⚠ 警告: DataSource 不是 HikariDataSource 类型！");
            System.out.println("  实际类型: " + dataSource.getClass().getName());
        }
    }

    // =========================================================================
    // 诊断测试 03：SQL 初始化脚本诊断
    // =========================================================================

    /**
     * 【诊断项 03】SQL 初始化脚本诊断
     *
     * <p><b>【排查什么】</b></p>
     * <p>
     * 检查 schema.sql 和 data.sql 中定义的表和初始数据是否正确存在。
     * 验证 SQL 初始化脚本是否已成功执行。
     * </p>
     *
     * <p><b>【为什么会导致启动卡住】</b></p>
     * <p>
     * 配置了 {@code spring.sql.init.mode: always} 后，每次启动都会执行 schema.sql 和 data.sql。
     * 如果脚本中存在语法错误、死锁、或长时间运行的语句，会导致启动卡住。
     * 虽然配置了 {@code continue-on-error: true}，但某些严重的 SQL 错误仍可能阻塞执行。
     * </p>
     *
     * <p><b>【常见问题】</b></p>
     * <ul>
     *   <li>CREATE INDEX 没有 IF NOT EXISTS → 第二次启动时会报"索引已存在"错误</li>
     *   <li>外键依赖顺序错误 → 被引用的表还没创建就创建了新表</li>
     *   <li>INSERT 语句数据冲突 → 唯一约束冲突（但 INSERT IGNORE 可以避免）</li>
     * </ul>
     */
    @Test
    @Order(3)
    @DisplayName("03 - SQL 初始化脚本诊断（表和初始数据检查）")
    void test03_sqlInitialization() {
        System.out.println("========================================");
        System.out.println("【诊断项 03】SQL 初始化脚本诊断");
        System.out.println("========================================");

        // 1. 定义项目应有的所有表（与 schema.sql 中的 CREATE TABLE 对应）
        String[] expectedTables = {
                "user", "doctor", "elder", "account", "account_transaction",
                "health_record", "health_assessment", "health_alert",
                "followup_plan", "followup_record", "intervention_record", "doctor_elder"
        };

        // 2. 逐表检查是否存在
        System.out.println("\n[表存在性检查]");
        for (String table : expectedTables) {
            try {
                // 使用 INFORMATION_SCHEMA 查询表是否存在
                Integer count = jdbcTemplate.queryForObject(
                        "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES " +
                                "WHERE TABLE_SCHEMA = 'zhyl_doc_service' AND TABLE_NAME = ?",
                        Integer.class,
                        table
                );
                if (count != null && count > 0) {
                    System.out.println("  ✓ 表 " + table + " 存在");
                } else {
                    System.out.println("  ✗ 表 " + table + " 不存在！请检查 schema.sql");
                }
            } catch (Exception e) {
                System.out.println("  ✗ 检查表 " + table + " 时出错: " + e.getMessage());
            }
        }

        // 3. 检查关键表的初始数据是否存在
        System.out.println("\n[初始数据检查]");
        checkTableRowCount("user");
        checkTableRowCount("doctor");
        checkTableRowCount("elder");
        checkTableRowCount("account");
        checkTableRowCount("health_record");
        checkTableRowCount("health_assessment");
        checkTableRowCount("health_alert");
        checkTableRowCount("followup_plan");
        checkTableRowCount("followup_record");
        checkTableRowCount("intervention_record");
        checkTableRowCount("doctor_elder");

        // 4. 检查索引是否存在
        System.out.println("\n[索引检查（部分关键索引）]");
        checkIndexExists("health_record", "idx_health_record_elder_time");
        checkIndexExists("health_alert", "idx_alert_elder_handled");
        checkIndexExists("followup_plan", "idx_followup_plan_elder");
        checkIndexExists("user", "idx_user_role");
    }

    /**
     * 辅助方法：检查指定表的行数
     *
     * @param tableName 表名
     */
    private void checkTableRowCount(String tableName) {
        try {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM " + tableName, Integer.class);
            System.out.println("  " + tableName + ": " + count + " 条记录"
                    + (count == 0 ? " ⚠ 数据为空，请检查 data.sql" : " ✓"));
        } catch (Exception e) {
            System.out.println("  " + tableName + ": 查询失败 - " + e.getMessage());
        }
    }

    /**
     * 辅助方法：检查指定索引是否存在
     *
     * @param tableName 表名
     * @param indexName 索引名
     */
    private void checkIndexExists(String tableName, String indexName) {
        try {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS " +
                            "WHERE TABLE_SCHEMA = 'zhyl_doc_service' " +
                            "AND TABLE_NAME = ? AND INDEX_NAME = ?",
                    Integer.class,
                    tableName, indexName
            );
            if (count != null && count > 0) {
                System.out.println("  ✓ 索引 " + indexName + " (表: " + tableName + ")");
            } else {
                System.out.println("  ✗ 索引 " + indexName + " (表: " + tableName + ") 不存在");
            }
        } catch (Exception e) {
            System.out.println("  ✗ 检查索引 " + indexName + " 时出错: " + e.getMessage());
        }
    }

    // =========================================================================
    // 诊断测试 04：Redis 连接诊断
    // =========================================================================

    /**
     * 【诊断项 04】Redis 连接诊断
     *
     * <p><b>【排查什么】</b></p>
     * <p>
     * 检查 Redis 服务是否启动、端口是否可达、连接是否正常。
     * </p>
     *
     * <p><b>【为什么会导致启动卡住 —— 最常见的元凶！】</b></p>
     * <p>
     * 这是启动卡住最常见的原因！如果 Redis 服务没有启动：
     * <ul>
     *   <li>Spring Boot 在创建 RedisTemplate Bean 时需要连接 Redis</li>
     *   <li>如果 Redis 连接池的 max-wait 配置为 -1（无限等待），则会一直阻塞</li>
     *   <li>即使 timeout 配置了 10000ms，Lettuce 客户端在某些情况下也可能无限重试</li>
     *   <li>表现：控制台只有 HikariCP 的日志，看不到启动成功消息</li>
     * </ul>
     * </p>
     *
     * <p><b>【解决方案】</b></p>
     * <ul>
     *   <li>方案 A：启动 Redis 服务 → PowerShell 执行 {@code redis-server}</li>
     *   <li>方案 B：修改配置中的 max-wait 为有限值（如 5000ms），timeout 改为 5000</li>
     *   <li>方案 C：如果暂时不需要 Redis，可以排除 Redis 自动配置</li>
     * </ul>
     */
    @Test
    @Order(4)
    @DisplayName("04 - Redis 连接诊断（最常见的启动卡住原因）")
    void test04_redisConnection() {
        System.out.println("========================================");
        System.out.println("【诊断项 04】Redis 连接诊断");
        System.out.println("  ★ 这是启动卡住最常见的原因！ ★");
        System.out.println("========================================");

        // 1. 打印配置信息
        System.out.println("\n[配置信息]");
        System.out.println("  Redis 主机: " + redisHost);
        System.out.println("  Redis 端口: " + redisPort);

        // 2. 先测试端口是否可达（TCP 层面）
        System.out.println("\n[端口连通性测试]");
        try (Socket socket = new Socket()) {
            // 设置 5 秒连接超时，避免无限等待
            socket.connect(new InetSocketAddress(redisHost, redisPort), 5000);
            System.out.println("  ✓ Redis 端口 " + redisPort + " 可达");
        } catch (Exception e) {
            System.out.println("  ✗ Redis 端口 " + redisPort + " 不可达！");
            System.out.println("  错误信息: " + e.getMessage());
            System.out.println("\n[排查建议]");
            System.out.println("  1. 检查 Redis 服务是否启动: PowerShell 执行 redis-cli ping");
            System.out.println("  2. 如果返回 PONG 说明 Redis 正常，否则需要启动 Redis");
            System.out.println("  3. 启动 Redis: PowerShell 执行 redis-server");
            System.out.println("  4. 如果没有安装 Redis，可以修改配置排除 Redis 自动配置");
            System.out.println("  5. 修改 application-dev.yml 中 max-wait 为 5000ms（避免无限等待）");
            return;
        }

        // 3. 测试 Redis 操作是否正常
        System.out.println("\n[Redis 操作测试]");
        try {
            // 写入测试数据
            String testKey = "diagnostic:test:" + System.currentTimeMillis();
            String testValue = "hello_zhyl";
            redisTemplate.opsForValue().set(testKey, testValue);
            System.out.println("  ✓ Redis 写入成功: " + testKey + " = " + testValue);

            // 读取测试数据
            Object readValue = redisTemplate.opsForValue().get(testKey);
            if (testValue.equals(readValue)) {
                System.out.println("  ✓ Redis 读取成功: " + readValue);
            } else {
                System.out.println("  ✗ Redis 读取值不匹配！期望: " + testValue + "，实际: " + readValue);
            }

            // 删除测试数据
            redisTemplate.delete(testKey);
            System.out.println("  ✓ Redis 删除成功");

            System.out.println("\n[结论] Redis 服务完全正常 ✓");
        } catch (Exception e) {
            System.out.println("  ✗ Redis 操作失败！");
            System.out.println("  错误信息: " + e.getMessage());
            System.out.println("\n[排查建议]");
            System.out.println("  1. Redis 可能已连接但认证失败，检查 application-dev.yml 中的 password 配置");
            System.out.println("  2. Redis 可能内存不足，执行 redis-cli INFO memory 查看");
            System.out.println("  3. Redis 连接池可能耗尽，检查 max-active 配置");
        }
    }

    // =========================================================================
    // 诊断测试 05：端口占用诊断
    // =========================================================================

    /**
     * 【诊断项 05】应用端口占用诊断
     *
     * <p><b>【排查什么】</b></p>
     * <p>
     * 检查应用配置的端口（默认 8080）是否被其他程序占用。
     * </p>
     *
     * <p><b>【为什么会导致启动卡住】</b></p>
     * <p>
     * 如果 8080 端口已被其他程序占用，Spring Boot 的嵌入式 Tomcat 在启动时
     * 会抛出 BindException（端口绑定失败）。在某些情况下，Spring 会尝试重试绑定，
     * 导致启动过程看起来"卡住"了。
     * </p>
     *
     * <p><b>【解决方案】</b></p>
     * <ul>
     *   <li>方案 A：关闭占用 8080 端口的程序</li>
     *   <li>方案 B：修改 application.yml 中的 server.port 为其他端口（如 8081）</li>
     * </ul>
     */
    @Test
    @Order(5)
    @DisplayName("05 - 应用端口占用诊断")
    void test05_portAvailability() {
        System.out.println("========================================");
        System.out.println("【诊断项 05】应用端口占用诊断");
        System.out.println("========================================");

        System.out.println("\n[检查端口] " + serverPort);

        // 尝试绑定端口来检测是否被占用
        try (java.net.ServerSocket serverSocket = new java.net.ServerSocket(serverPort)) {
            // 如果能成功绑定，说明端口空闲
            System.out.println("  ✓ 端口 " + serverPort + " 空闲，可以正常使用");
            System.out.println("  注意: 如果应用已经在运行，此测试可能显示端口被占用（被自身占用），这是正常的");
        } catch (java.net.BindException e) {
            System.out.println("  ✗ 端口 " + serverPort + " 已被占用！");
            System.out.println("  错误信息: " + e.getMessage());
            System.out.println("\n[排查建议]");
            System.out.println("  1. 查找占用端口的进程: PowerShell 执行 netstat -ano | findstr :" + serverPort);
            System.out.println("  2. 根据最后一列的 PID 查找进程: tasklist | findstr <PID>");
            System.out.println("  3. 关闭占用进程，或修改 application.yml 中的 server.port");
            System.out.println("\n[常见占用 8080 端口的程序]");
            System.out.println("  - 其他 Spring Boot 应用");
            System.out.println("  - Tomcat 服务器");
            System.out.println("  - 某些代理软件");
        } catch (Exception e) {
            System.out.println("  ⚠ 检查端口时出现异常: " + e.getMessage());
        }
    }

    // =========================================================================
    // 诊断测试 06：文件系统诊断
    // =========================================================================

    /**
     * 【诊断项 06】文件系统诊断
     *
     * <p><b>【排查什么】</b></p>
     * <p>
     * 检查文件上传目录是否存在、是否有读写权限。
     * </p>
     *
     * <p><b>【为什么会导致启动问题】</b></p>
     * <p>
     * 如果配置的文件上传路径不存在且应用尝试在启动时创建该目录，
     * 但磁盘权限不足或路径无效，可能导致启动异常。
     * </p>
     */
    @Test
    @Order(6)
    @DisplayName("06 - 文件系统诊断（上传目录检查）")
    void test06_fileSystem() {
        System.out.println("========================================");
        System.out.println("【诊断项 06】文件系统诊断");
        System.out.println("========================================");

        System.out.println("\n[配置的上传路径] " + uploadPath);

        File uploadDir = new File(uploadPath);

        // 1. 检查目录是否存在
        if (uploadDir.exists()) {
            System.out.println("  ✓ 上传目录存在");

            // 2. 检查是否为目录（而不是文件）
            if (uploadDir.isDirectory()) {
                System.out.println("  ✓ 路径指向一个目录");
            } else {
                System.out.println("  ✗ 路径指向一个文件，而不是目录！请删除该文件并创建同名目录");
            }

            // 3. 检查读写权限
            System.out.println("  可读: " + (uploadDir.canRead() ? "✓" : "✗"));
            System.out.println("  可写: " + (uploadDir.canWrite() ? "✓" : "✗"));
            System.out.println("  可执行: " + (uploadDir.canExecute() ? "✓" : "✗"));
        } else {
            System.out.println("  ⚠ 上传目录不存在，尝试创建...");
            boolean created = uploadDir.mkdirs();
            if (created) {
                System.out.println("  ✓ 目录创建成功: " + uploadPath);
                // 清理：删除刚创建的测试目录
                uploadDir.delete();
                System.out.println("  （测试目录已清理）");
            } else {
                System.out.println("  ✗ 目录创建失败！请检查磁盘权限或路径是否合法");
                System.out.println("\n[排查建议]");
                System.out.println("  1. 检查路径是否包含非法字符");
                System.out.println("  2. 检查磁盘是否有足够空间");
                System.out.println("  3. 以管理员身份运行 IDE 或终端");
            }
        }

        // 4. 检查磁盘空间
        System.out.println("\n[磁盘空间]");
        File root = new File(uploadPath.substring(0, 3)); // 获取根目录（如 "D:/"）
        System.out.println("  总空间: " + (root.getTotalSpace() / 1024 / 1024 / 1024) + " GB");
        System.out.println("  可用空间: " + (root.getFreeSpace() / 1024 / 1024 / 1024) + " GB");
        System.out.println("  已用空间: " + ((root.getTotalSpace() - root.getFreeSpace()) / 1024 / 1024 / 1024) + " GB");
    }

    // =========================================================================
    // 诊断测试 07：Spring 上下文完整性诊断
    // =========================================================================

    /**
     * 【诊断项 07】Spring 上下文完整性诊断
     *
     * <p><b>【排查什么】</b></p>
     * <p>
     * 检查 Spring 应用上下文是否能正常加载，所有 Bean 是否能正常创建和注入。
     * 如果本测试能通过，说明 Spring Boot 实际上已经可以正常启动了。
     * </p>
     *
     * <p><b>【为什么这个测试很重要】</b></p>
     * <p>
     * 如果本测试类的所有方法都能成功执行，说明 Spring 上下文已经成功加载，
     * 所有 Bean（DataSource、RedisTemplate、JdbcTemplate 等）都已正常创建。
     * 这意味着应用本身是可以正常启动的，"卡住"可能是其他原因（如日志太多看不到启动消息）。
     * </p>
     */
    @Test
    @Order(7)
    @DisplayName("07 - Spring 上下文完整性诊断（Bean 注入检查）")
    void test07_springContext() {
        System.out.println("========================================");
        System.out.println("【诊断项 07】Spring 上下文完整性诊断");
        System.out.println("========================================");

        // 1. 检查关键 Bean 是否已注入
        System.out.println("\n[关键 Bean 注入检查]");
        System.out.println("  DataSource: " + (dataSource != null ? "✓ 已注入" : "✗ 未注入"));
        System.out.println("  RedisTemplate: " + (redisTemplate != null ? "✓ 已注入" : "✗ 未注入"));
        System.out.println("  JdbcTemplate: " + (jdbcTemplate != null ? "✓ 已注入" : "✗ 未注入"));

        // 2. 检查 DataSource 类型
        System.out.println("\n[DataSource 类型] " + dataSource.getClass().getSimpleName());

        // 3. 如果能走到这里，说明 Spring 上下文加载成功
        System.out.println("\n[结论]");
        if (dataSource != null && redisTemplate != null && jdbcTemplate != null) {
            System.out.println("  ✓ Spring 上下文加载成功，所有关键 Bean 正常注入！");
            System.out.println("  ✓ 如果应用启动看起来'卡住'，可能是以下原因:");
            System.out.println("    1. DEBUG 日志太多，启动成功消息被刷掉了");
            System.out.println("    2. 尝试直接访问 http://localhost:" + serverPort + "/api 看是否有响应");
            System.out.println("    3. 降低日志级别: 将 application-dev.yml 中的 debug 改为 info");
        } else {
            System.out.println("  ✗ 部分 Bean 未注入，Spring 上下文可能有问题");
        }
    }

    // =========================================================================
    // 诊断测试 08：综合诊断报告
    // =========================================================================

    /**
     * 【诊断项 08】综合诊断报告
     *
     * <p><b>【排查什么】</b></p>
     * <p>
     * 汇总所有诊断项的结果，生成一份综合报告，帮助快速定位问题。
     * </p>
     */
    @Test
    @Order(8)
    @DisplayName("08 - 综合诊断报告")
    void test08_summaryReport() {
        System.out.println("╔════════════════════════════════════════════════════════╗");
        System.out.println("║          项目启动诊断 —— 综合报告                      ║");
        System.out.println("╠════════════════════════════════════════════════════════╣");
        System.out.println("║ 应用名称: zhyl-doc-service                             ║");
        System.out.println("║ 应用端口: " + String.format("%-41s", serverPort + "") + "║");
        System.out.println("║ 数据库 URL: " + String.format("%-38s", dbUrl.substring(0, Math.min(dbUrl.length(), 38))) + "║");
        System.out.println("║ Redis: " + String.format("%-43s", redisHost + ":" + redisPort) + "║");
        System.out.println("║ 上传路径: " + String.format("%-40s", uploadPath) + "║");
        System.out.println("╠════════════════════════════════════════════════════════╣");
        System.out.println("║ 诊断项检查结果:                                       ║");

        // 逐项检查并输出结果
        String[][] checks = {
                checkItem("MySQL 连接", this::checkMysql),
                checkItem("HikariCP 连接池", this::checkHikari),
                checkItem("SQL 初始化（表和数据）", this::checkSqlInit),
                checkItem("Redis 连接", this::checkRedis),
                checkItem("端口可用性", this::checkPort),
                checkItem("文件系统", this::checkFileSystem),
                checkItem("Spring 上下文", this::checkContext),
        };

        for (String[] check : checks) {
            String status = check[0].equals("✓") ? "  " + check[0] + " " + check[1]
                    : "  " + check[0] + " " + check[1];
            // 补齐空格使输出对齐
            String padded = String.format("  %-4s %-36s", check[0], check[1]);
            System.out.println("║" + padded + " ║");
        }

        System.out.println("╠════════════════════════════════════════════════════════╣");
        System.out.println("║ 如果所有项目都 ✓，请尝试:                              ║");
        System.out.println("║ 1. 降低日志级别（debug → info）重新启动               ║");
        System.out.println("║ 2. 直接访问 http://localhost:" + serverPort + "/api 验证               ║");
        System.out.println("║ 3. 检查是否有 Spring Security 默认登录页拦截           ║");
        System.out.println("╚════════════════════════════════════════════════════════╝");
    }

    // ==================== 辅助方法：各项检查 ====================

    private String[] checkMysql() {
        try (Connection conn = dataSource.getConnection()) {
            return conn.isValid(3) ? new String[]{"✓", "MySQL 连接正常"} : new String[]{"✗", "MySQL 连接无效"};
        } catch (Exception e) {
            return new String[]{"✗", "MySQL 连接失败: " + e.getMessage()};
        }
    }

    private String[] checkHikari() {
        return dataSource instanceof com.zaxxer.hikari.HikariDataSource
                ? new String[]{"✓", "HikariCP 连接池正常"}
                : new String[]{"⚠", "非 HikariCP 连接池"};
    }

    private String[] checkSqlInit() {
        try {
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = 'zhyl_doc_service'",
                    Integer.class);
            return count != null && count >= 12
                    ? new String[]{"✓", "SQL 初始化正常 (" + count + " 张表)"}
                    : new String[]{"✗", "表数量不足 (仅 " + count + " 张)"};
        } catch (Exception e) {
            return new String[]{"✗", "SQL 查询失败: " + e.getMessage()};
        }
    }

    private String[] checkRedis() {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(redisHost, redisPort), 5000);
            redisTemplate.opsForValue().set("diagnostic:ping", "pong");
            redisTemplate.delete("diagnostic:ping");
            return new String[]{"✓", "Redis 连接和操作正常"};
        } catch (Exception e) {
            return new String[]{"✗", "Redis 不可用: " + e.getMessage()};
        }
    }

    private String[] checkPort() {
        try (java.net.ServerSocket ss = new java.net.ServerSocket(serverPort)) {
            return new String[]{"✓", "端口 " + serverPort + " 可用"};
        } catch (Exception e) {
            return new String[]{"✗", "端口 " + serverPort + " 被占用"};
        }
    }

    private String[] checkFileSystem() {
        File dir = new File(uploadPath);
        if (dir.exists() && dir.canWrite()) {
            return new String[]{"✓", "上传目录可写"};
        } else if (dir.mkdirs()) {
            dir.delete();
            return new String[]{"✓", "上传目录可创建"};
        } else {
            return new String[]{"✗", "上传目录不可用"};
        }
    }

    private String[] checkContext() {
        boolean allInjected = dataSource != null && redisTemplate != null && jdbcTemplate != null;
        return allInjected
                ? new String[]{"✓", "Spring 上下文加载正常"}
                : new String[]{"✗", "部分 Bean 未注入"};
    }

    /**
     * 辅助方法：执行单项检查并返回结果数组
     *
     * @param name   检查项名称（未使用，仅用于语义）
     * @param checker 检查逻辑
     * @return [状态符号, 描述信息]
     */
    private String[] checkItem(String name, java.util.function.Supplier<String[]> checker) {
        try {
            return checker.get();
        } catch (Exception e) {
            return new String[]{"✗", "检查异常: " + e.getMessage()};
        }
    }
}
