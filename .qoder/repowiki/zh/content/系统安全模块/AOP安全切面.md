# AOP安全切面

<cite>
**本文引用的文件**
- [OperationLog.java](file://src/main/java/com/cdut/zhyldocservice/annotation/OperationLog.java)
- [OperationLogAspect.java](file://src/main/java/com/cdut/zhyldocservice/aspect/OperationLogAspect.java)
- [PerformanceMonitorAspect.java](file://src/main/java/com/cdut/zhyldocservice/aspect/PerformanceMonitorAspect.java)
- [WebMvcConfig.java](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java)
- [JwtInterceptor.java](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java)
- [AuthController.java](file://src/main/java/com/cdut/zhyldocservice/controller/AuthController.java)
- [ElderController.java](file://src/main/java/com/cdut/zhyldocservice/controller/ElderController.java)
- [application.yml](file://src/main/resources/application.yml)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖分析](#依赖分析)
7. [性能考虑](#性能考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件面向AOP安全与性能监控场景，系统性梳理并说明以下能力：
- 操作日志注解与切面：如何标注、拦截、采集参数与响应，并进行日志输出与敏感信息过滤。
- 性能监控切面：基于环绕通知统计执行耗时、区分接口类型并设置阈值告警。
- 切面配置与扩展：如何启用切面、如何在控制器方法上使用注解、如何自定义扩展。
- 性能优化与监控数据存储策略：降低开销、避免敏感信息泄露、合理落库或落盘。

## 项目结构
围绕AOP安全与性能监控的关键目录与文件如下：
- 注解层：用于声明式开启操作日志记录
- 切面层：实现前置/返回/异常通知与性能监控
- 控制器层：业务入口，配合注解完成日志与性能监控
- Web配置层：注册拦截器与过滤器，确保切面前后端链路完整
- 日志配置：统一日志级别与滚动策略

```mermaid
graph TB
subgraph "应用启动"
APP["应用入口<br/>ZhylDocServiceApplication"]
end
subgraph "Web层"
MVC["WebMvc配置<br/>注册拦截器/过滤器"]
INT["JWT拦截器<br/>鉴权"]
CTRL["控制器层<br/>业务入口"]
end
subgraph "AOP层"
ANNO["操作日志注解<br/>@OperationLog"]
OLA["操作日志切面<br/>OperationLogAspect"]
PMA["性能监控切面<br/>PerformanceMonitorAspect"]
end
subgraph "基础设施"
LOG["日志配置<br/>application.yml"]
end
APP --> MVC --> INT --> CTRL
CTRL --> ANNO --> OLA
CTRL --> PMA
OLA --> LOG
PMA --> LOG
```

图表来源
- [WebMvcConfig.java:34-53](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L34-L53)
- [JwtInterceptor.java:38-74](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java#L38-L74)
- [OperationLog.java:9-38](file://src/main/java/com/cdut/zhyldocservice/annotation/OperationLog.java#L9-L38)
- [OperationLogAspect.java:46-147](file://src/main/java/com/cdut/zhyldocservice/aspect/OperationLogAspect.java#L46-L147)
- [PerformanceMonitorAspect.java:37-98](file://src/main/java/com/cdut/zhyldocservice/aspect/PerformanceMonitorAspect.java#L37-L98)
- [application.yml:56-69](file://src/main/resources/application.yml#L56-L69)

章节来源
- [WebMvcConfig.java:19-93](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L19-L93)
- [application.yml:56-84](file://src/main/resources/application.yml#L56-L84)

## 核心组件
- 操作日志注解：提供模块、类型、描述、是否保存请求/响应数据等配置项，作用于方法级别。
- 操作日志切面：通过前置/返回/异常通知，采集请求上下文、参数、响应、耗时、错误信息等，进行结构化日志输出。
- 性能监控切面：对控制器方法进行环绕监控，按接口类型设定不同阈值，记录耗时并告警。

章节来源
- [OperationLog.java:9-38](file://src/main/java/com/cdut/zhyldocservice/annotation/OperationLog.java#L9-L38)
- [OperationLogAspect.java:26-199](file://src/main/java/com/cdut/zhyldocservice/aspect/OperationLogAspect.java#L26-L199)
- [PerformanceMonitorAspect.java:14-100](file://src/main/java/com/cdut/zhyldocservice/aspect/PerformanceMonitorAspect.java#L14-L100)

## 架构总览
下图展示了从请求进入至切面拦截、日志记录与性能监控的整体流程。

```mermaid
sequenceDiagram
participant C as "客户端"
participant W as "WebMvc配置"
participant I as "JWT拦截器"
participant CTRL as "控制器方法"
participant O as "操作日志切面"
participant P as "性能监控切面"
participant L as "日志系统"
C->>W : "HTTP请求"
W->>I : "进入拦截器链"
I-->>W : "鉴权通过/拒绝"
W->>CTRL : "转发到控制器"
CTRL->>O : "@OperationLog 前置通知"
O->>L : "记录开始日志"
CTRL->>P : "环绕通知开始"
P->>CTRL : "proceed() 执行业务"
CTRL-->>P : "返回结果/抛出异常"
P-->>O : "计算耗时并检查阈值"
alt 正常返回
O->>L : "记录成功日志"
else 异常
O->>L : "记录失败日志"
end
O-->>L : "清理线程变量"
```

图表来源
- [WebMvcConfig.java:34-53](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L34-L53)
- [JwtInterceptor.java:38-74](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java#L38-L74)
- [OperationLogAspect.java:46-147](file://src/main/java/com/cdut/zhyldocservice/aspect/OperationLogAspect.java#L46-L147)
- [PerformanceMonitorAspect.java:45-98](file://src/main/java/com/cdut/zhyldocservice/aspect/PerformanceMonitorAspect.java#L45-L98)

## 详细组件分析

### 操作日志注解与切面
- 注解字段与语义
  - 模块：用于标识业务域或功能模块
  - 类型：操作类别，如新增、修改、删除、查询、导出、登录、登出等
  - 描述：对本次操作的简要说明
  - 保存请求数据：是否序列化请求参数写入日志
  - 保存响应数据：是否序列化响应内容写入日志（并对长文本做截断）
- 切面实现要点
  - 使用线程局部变量保存开始时间与注解实例，保证多线程隔离
  - 前置通知：采集请求URL、方法、客户端IP、请求参数（过滤不可序列化对象），输出“开始”日志
  - 返回通知：计算耗时，可选输出响应数据（限制长度），输出“成功”日志
  - 异常通知：计算耗时，记录错误信息，输出“失败”日志
  - IP解析：兼容多种代理头，取首个IP
  - 参数过滤：对请求/响应对象进行占位替换，避免序列化失败与敏感信息泄露
  - 清理：在finally中移除线程变量，防止内存泄漏

```mermaid
classDiagram
class OperationLog {
+String module()
+String type()
+String description()
+boolean saveRequestData()
+boolean saveResponseData()
}
class OperationLogAspect {
-ObjectMapper objectMapper
-ThreadLocal~Long~ startTime
-ThreadLocal~OperationLog~ opLog
+doBefore(joinPoint, operationLog)
+doAfterReturning(joinPoint, operationLog, result)
+doAfterThrowing(joinPoint, operationLog, ex)
-getClientIp(request)
-filterSerializableArgs(args)
-clearThreadLocal()
}
OperationLogAspect ..> OperationLog : "读取注解配置"
```

图表来源
- [OperationLog.java:9-38](file://src/main/java/com/cdut/zhyldocservice/annotation/OperationLog.java#L9-L38)
- [OperationLogAspect.java:26-199](file://src/main/java/com/cdut/zhyldocservice/aspect/OperationLogAspect.java#L26-L199)

章节来源
- [OperationLog.java:9-38](file://src/main/java/com/cdut/zhyldocservice/annotation/OperationLog.java#L9-L38)
- [OperationLogAspect.java:46-199](file://src/main/java/com/cdut/zhyldocservice/aspect/OperationLogAspect.java#L46-L199)

### 性能监控切面
- 切入点：匹配控制器包下的所有方法
- 环绕通知：记录开始时间，执行目标方法，计算耗时
- 阈值策略：
  - 登录接口：超过3秒告警
  - 报表导出接口：超过15秒告警
  - 普通查询接口：超过5秒告警
- 日志策略：根据阈值输出info/warn/debug，异常时记录错误与耗时并重新抛出

```mermaid
flowchart TD
Start(["进入环绕通知"]) --> Mark["记录开始时间"]
Mark --> Proceed["执行目标方法"]
Proceed --> Cost["计算耗时"]
Cost --> Type{"接口类型判定"}
Type --> |登录| CheckLogin["> 3000ms?"]
Type --> |导出| CheckExport["> 15000ms?"]
Type --> |其他| CheckQuery["> 5000ms?"]
CheckLogin --> |是| WarnLogin["记录告警日志"]
CheckLogin --> |否| InfoLogin["记录正常日志"]
CheckExport --> |是| WarnExport["记录告警日志"]
CheckExport --> |否| InfoExport["记录正常日志"]
CheckQuery --> |是| WarnQuery["记录告警日志"]
CheckQuery --> |否| DebugQuery["记录调试日志"]
WarnLogin --> End(["结束"])
InfoLogin --> End
WarnExport --> End
InfoExport --> End
WarnQuery --> End
DebugQuery --> End
```

图表来源
- [PerformanceMonitorAspect.java:45-98](file://src/main/java/com/cdut/zhyldocservice/aspect/PerformanceMonitorAspect.java#L45-L98)

章节来源
- [PerformanceMonitorAspect.java:14-100](file://src/main/java/com/cdut/zhyldocservice/aspect/PerformanceMonitorAspect.java#L14-L100)

### 使用示例与最佳实践
- 在控制器方法上添加注解以启用操作日志
  - 示例参考：登录接口、导出接口等
- 建议
  - 对涉及敏感信息的接口关闭保存响应数据
  - 合理设置saveRequestData/saveResponseData，避免日志过大
  - 对批量导出、复杂查询等接口，结合性能监控阈值进行专项优化

章节来源
- [AuthController.java:33-37](file://src/main/java/com/cdut/zhyldocservice/controller/AuthController.java#L33-L37)
- [ElderController.java:85-103](file://src/main/java/com/cdut/zhyldocservice/controller/ElderController.java#L85-L103)

## 依赖分析
- 组件耦合
  - 切面依赖注解与Web上下文（请求属性、线程局部变量）
  - 性能切面仅依赖方法签名与计时，耦合度低
- 外部依赖
  - JSON序列化：Jackson ObjectMapper
  - 日志：SLF4J + Logback（按配置滚动）
  - Web栈：Spring MVC拦截器与过滤器链

```mermaid
graph LR
ANNO["@OperationLog"] --> OLA["OperationLogAspect"]
CTRL["控制器"] --> OLA
CTRL --> PMA["PerformanceMonitorAspect"]
OLA --> OBJ["ObjectMapper"]
OLA --> REQ["ServletRequestAttributes"]
PMA --> CTRL
```

图表来源
- [OperationLogAspect.java:31-199](file://src/main/java/com/cdut/zhyldocservice/aspect/OperationLogAspect.java#L31-L199)
- [PerformanceMonitorAspect.java:45-98](file://src/main/java/com/cdut/zhyldocservice/aspect/PerformanceMonitorAspect.java#L45-L98)

章节来源
- [OperationLogAspect.java:31-199](file://src/main/java/com/cdut/zhyldocservice/aspect/OperationLogAspect.java#L31-L199)
- [PerformanceMonitorAspect.java:45-98](file://src/main/java/com/cdut/zhyldocservice/aspect/PerformanceMonitorAspect.java#L45-L98)

## 性能考虑
- 切面开销控制
  - 仅在必要方法上使用注解，避免全局扫描带来的额外成本
  - 关闭saveResponseData或限制长度，减少序列化与IO压力
  - 使用线程局部变量避免共享状态竞争
- 序列化与过滤
  - 对请求/响应对象进行不可序列化过滤，避免异常与重复序列化
- 日志级别与滚动
  - 结合application.yml的日志级别与滚动策略，避免磁盘IO瓶颈
- 监控阈值
  - 针对登录、导出、查询等接口设置差异化阈值，聚焦高风险场景

章节来源
- [OperationLogAspect.java:72-111](file://src/main/java/com/cdut/zhyldocservice/aspect/OperationLogAspect.java#L72-L111)
- [PerformanceMonitorAspect.java:71-98](file://src/main/java/com/cdut/zhyldocservice/aspect/PerformanceMonitorAspect.java#L71-L98)
- [application.yml:56-69](file://src/main/resources/application.yml#L56-L69)

## 故障排查指南
- 操作日志未输出
  - 检查是否在目标方法上添加注解
  - 确认WebMvc配置已注册拦截器且未排除该路径
  - 查看日志级别是否过低被过滤
- 响应数据缺失或过长
  - saveResponseData默认关闭；如开启需注意长度限制
  - 若日志过大，建议关闭或缩短响应内容
- 性能告警频繁
  - 检查阈值是否合理，针对导出/查询接口适当放宽
  - 关注慢查询、数据库连接池、缓存命中率等
- IP显示异常
  - 确认代理链路与请求头是否正确传递

章节来源
- [WebMvcConfig.java:34-53](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L34-L53)
- [OperationLogAspect.java:152-171](file://src/main/java/com/cdut/zhyldocservice/aspect/OperationLogAspect.java#L152-L171)
- [application.yml:56-69](file://src/main/resources/application.yml#L56-L69)

## 结论
本方案通过注解驱动与AOP切面实现了“可插拔”的操作日志与性能监控能力。注解提供灵活的配置维度，切面在不侵入业务代码的前提下完成参数采集、耗时统计与异常捕获。结合合理的阈值与日志策略，可在保障可观测性的同时控制开销与风险。

## 附录

### 切面配置与启用方式
- 在应用入口类中启用组件扫描与切面生效（Spring Boot默认扫描路径通常已覆盖）
- Web层通过拦截器与过滤器链确保鉴权与安全前置
- 日志落盘与滚动策略由application.yml统一管理

章节来源
- [WebMvcConfig.java:19-93](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L19-L93)
- [application.yml:56-84](file://src/main/resources/application.yml#L56-L84)

### 自定义扩展建议
- 扩展注解字段：如增加“是否加密敏感字段”、“日志级别”等
- 扩展切面行为：在返回/异常通知中加入审计中心上报、异步落库、指标埋点
- 扩展阈值策略：支持动态阈值配置（如从配置中心拉取）

章节来源
- [OperationLog.java:9-38](file://src/main/java/com/cdut/zhyldocservice/annotation/OperationLog.java#L9-L38)
- [PerformanceMonitorAspect.java:19-32](file://src/main/java/com/cdut/zhyldocservice/aspect/PerformanceMonitorAspect.java#L19-L32)