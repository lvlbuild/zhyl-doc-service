# Redis缓存工具

<cite>
**本文档引用的文件**
- [RedisUtil.java](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java)
- [RedisConfig.java](file://src/main/java/com/cdut/zhyldocservice/config/RedisConfig.java)
- [application.yml](file://src/main/resources/application.yml)
- [application-dev.yml](file://src/main/resources/application-dev.yml)
- [AuthServiceImpl.java](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java)
- [DoctorServiceImpl.java](file://src/main/java/com/cdut/zhyldocservice/service/impl/DoctorServiceImpl.java)
- [pom.xml](file://pom.xml)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能考量](#性能考量)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件面向Redis缓存工具类的实现与使用，围绕以下目标展开：
- 深入解释Redis连接管理、命令封装与数据序列化机制
- 详解常见缓存操作：get()获取、set()设置、delete()删除、exists()存在性检查等
- 阐述分布式锁的实现原理与使用场景（含获取、释放与超时处理）
- 提供缓存策略设计与性能优化建议（过期时间、内存管理、缓存穿透防护）
- 展示在项目中的实际应用：用户会话缓存、配置信息缓存、热点数据加速
- 提出Redis集群配置、故障转移与监控告警方案

## 项目结构
该项目采用Spring Boot标准目录结构，Redis相关代码集中在工具类与配置类中，业务层通过注入工具类完成缓存操作。

```mermaid
graph TB
subgraph "配置层"
RC["RedisConfig.java<br/>RedisTemplate配置"]
APPYML["application.yml<br/>通用配置"]
APPDEV["application-dev.yml<br/>开发环境配置"]
end
subgraph "工具层"
RU["RedisUtil.java<br/>缓存工具类"]
end
subgraph "业务层"
ASI["AuthServiceImpl.java<br/>认证服务"]
DSPI["DoctorServiceImpl.java<br/>医生服务"]
end
RC --> RU
APPYML --> RC
APPDEV --> RC
RU --> ASI
RU --> DSPI
```

图表来源
- [RedisConfig.java:1-45](file://src/main/java/com/cdut/zhyldocservice/config/RedisConfig.java#L1-L45)
- [RedisUtil.java:1-306](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L1-L306)
- [AuthServiceImpl.java:1-302](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java#L1-L302)
- [DoctorServiceImpl.java:1-318](file://src/main/java/com/cdut/zhyldocservice/service/impl/DoctorServiceImpl.java#L1-L318)

章节来源
- [RedisConfig.java:1-45](file://src/main/java/com/cdut/zhyldocservice/config/RedisConfig.java#L1-L45)
- [application.yml:1-84](file://src/main/resources/application.yml#L1-L84)
- [application-dev.yml:1-86](file://src/main/resources/application-dev.yml#L1-L86)

## 核心组件
- RedisTemplate配置：统一设置Key/HashKey与Value/HashValue的序列化策略，确保跨语言与跨服务的数据一致性。
- RedisUtil工具类：封装常用缓存操作与业务场景方法（验证码、Token、登录失败次数、高频数据缓存）。
- 业务服务集成：认证服务与医生服务通过注入RedisUtil完成验证码、Token、登录失败次数等缓存逻辑。

章节来源
- [RedisConfig.java:27-44](file://src/main/java/com/cdut/zhyldocservice/config/RedisConfig.java#L27-L44)
- [RedisUtil.java:15-306](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L15-L306)
- [AuthServiceImpl.java:48-49](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java#L48-L49)
- [DoctorServiceImpl.java:65-66](file://src/main/java/com/cdut/zhyldocservice/service/impl/DoctorServiceImpl.java#L65-L66)

## 架构总览
Redis缓存架构由“配置层-工具层-业务层”三层构成，配置层提供统一的RedisTemplate；工具层提供高内聚的缓存能力；业务层按需调用工具类完成缓存操作。

```mermaid
graph TB
Client["客户端请求"] --> Controller["控制器/服务入口"]
Controller --> Service["业务服务"]
Service --> RU["RedisUtil 工具类"]
RU --> RT["RedisTemplate"]
RT --> Redis["Redis服务器"]
subgraph "配置层"
RC["RedisConfig"]
end
RC --> RT
```

图表来源
- [RedisConfig.java:27-44](file://src/main/java/com/cdut/zhyldocservice/config/RedisConfig.java#L27-L44)
- [RedisUtil.java:18-19](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L18-L19)
- [AuthServiceImpl.java:87-160](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java#L87-L160)

## 详细组件分析

### Redis连接管理与序列化机制
- 连接工厂：通过RedisConnectionFactory注入到RedisTemplate，实现与Redis服务器的连接管理。
- 序列化策略：
  - Key/HashKey：字符串序列化，保证键的可读性与一致性
  - Value/HashValue：JSON序列化，支持复杂对象存储与跨语言解析
- 作用域：全局生效于所有缓存操作，确保数据在不同模块间共享与兼容。

章节来源
- [RedisConfig.java:27-44](file://src/main/java/com/cdut/zhyldocservice/config/RedisConfig.java#L27-L44)

### Redis命令封装与数据结构
- 命令封装：
  - set/get/delete/hasKey/expire/getExpire/increment/batchDelete等基础命令
  - ValueOperations封装了字符串类型的键值操作
- 数据结构：
  - 字符串键值对用于存储验证码、Token、登录失败次数等
  - 使用前缀命名空间隔离不同业务域（如captcha:、token:、login:fail:）

章节来源
- [RedisUtil.java:67-163](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L67-L163)

### 缓存操作方法详解
- get(key)：获取缓存值，返回Object
- get(key, Class<T>)：按指定类型安全获取缓存值
- set(key, value)：设置缓存值，无过期时间
- set(key, value, timeout, unit)：设置缓存值并指定过期时间
- delete(key)：删除缓存键
- hasKey(key)：判断键是否存在
- expire(key, timeout, unit)：设置过期时间
- getExpire(key)：获取剩余过期时间（秒）
- increment(key, delta)：原子递增
- deleteBatch(keys)：批量删除

章节来源
- [RedisUtil.java:89-163](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L89-L163)

### 业务场景方法
- 验证码相关：saveCaptcha/getCaptcha/deleteCaptcha（5分钟过期）
- Token相关：saveToken/getToken/deleteToken/refreshToken（24小时过期）
- 登录失败次数：incrementLoginFailCount/getLoginFailCount/clearLoginFailCount/isAccountLocked（30分钟窗口，最多5次失败锁定）
- 高频数据缓存：getOrLoad(key, expireTime, unit, loader)（懒加载与过期控制）

章节来源
- [RedisUtil.java:165-305](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L165-L305)

### 分布式锁实现与使用场景
当前仓库未发现基于Redis的分布式锁实现。若需实现分布式锁，推荐采用Redis SET命令的NX EX选项实现“获取锁”，并结合Lua脚本实现“释放锁”的原子性，同时设置合理的超时时间防止死锁。

```mermaid
flowchart TD
Start(["开始"]) --> Acquire["尝试获取锁<br/>SET key value NX EX ttl"]
Acquire --> Acquired{"获取成功？"}
Acquired --> |否| Retry["等待后重试/快速失败"]
Acquired --> |是| Execute["执行业务逻辑"]
Execute --> Release["释放锁<br/>Lua脚本判断持有者并DEL key"]
Release --> End(["结束"])
Retry --> End
```

[本图为概念流程图，不对应具体源码文件]

### 实际应用场景
- 用户会话缓存：使用Token前缀与24小时过期策略，结合刷新机制延长会话生命周期
- 配置信息缓存：使用getOrLoad方法缓存高频读取的配置，设置合理过期时间
- 热点数据加速：对热点查询结果进行缓存，减少数据库压力

章节来源
- [AuthServiceImpl.java:198-230](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java#L198-L230)
- [AuthServiceImpl.java:232-264](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java#L232-L264)
- [DoctorServiceImpl.java:150-183](file://src/main/java/com/cdut/zhyldocservice/service/impl/DoctorServiceImpl.java#L150-L183)

### 缓存策略设计与性能优化
- 过期时间设置：验证码5分钟、Token24小时、登录失败次数30分钟窗口、登录尝试次数1小时窗口
- 内存管理：合理设置连接池大小与等待时间，避免连接池耗尽导致阻塞
- 缓存穿透防护：对空值也进行短时缓存，或使用布隆过滤器（需额外实现）
- 缓存雪崩与击穿：为过期时间增加抖动，避免同一时刻大量失效

章节来源
- [RedisUtil.java:23-60](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L23-L60)
- [application-dev.yml:26-31](file://src/main/resources/application-dev.yml#L26-L31)

### Redis集群配置、故障转移与监控告警
- 集群配置：当前使用单机配置，若需集群部署，应调整连接工厂与哨兵/集群模式配置
- 故障转移：启用哨兵或集群模式，配置主从切换与自动恢复
- 监控告警：接入Redis监控指标（内存、连接数、慢查询、QPS），设置阈值告警

[本节为通用实践建议，不直接分析具体源码文件]

## 依赖关系分析
- RedisUtil依赖RedisTemplate，后者由RedisConfig配置并注入
- 业务服务通过@Autowired注入RedisUtil，实现缓存功能
- 项目依赖spring-boot-starter-data-redis与commons-pool2

```mermaid
classDiagram
class RedisConfig {
+redisTemplate(connectionFactory)
}
class RedisTemplate
class RedisUtil {
+set(key,value)
+get(key)
+delete(key)
+hasKey(key)
+expire(key,timeout,unit)
+getExpire(key)
+increment(key,delta)
+deleteBatch(keys)
+saveCaptcha(phone,code)
+getCaptcha(phone)
+deleteCaptcha(phone)
+saveToken(userId,token)
+getToken(userId)
+deleteToken(userId)
+refreshToken(userId)
+incrementLoginFailCount(username)
+getLoginFailCount(username)
+clearLoginFailCount(username)
+isAccountLocked(username)
+getOrLoad(key,expireTime,unit,loader)
}
class AuthServiceImpl {
-redisUtil
}
class DoctorServiceImpl {
-redisUtil
}
RedisConfig --> RedisTemplate : "创建并配置"
RedisUtil --> RedisTemplate : "使用"
AuthServiceImpl --> RedisUtil : "依赖"
DoctorServiceImpl --> RedisUtil : "依赖"
```

图表来源
- [RedisConfig.java:27-44](file://src/main/java/com/cdut/zhyldocservice/config/RedisConfig.java#L27-L44)
- [RedisUtil.java:18-19](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L18-L19)
- [AuthServiceImpl.java:48-49](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java#L48-L49)
- [DoctorServiceImpl.java:65-66](file://src/main/java/com/cdut/zhyldocservice/service/impl/DoctorServiceImpl.java#L65-L66)

章节来源
- [pom.xml:61-71](file://pom.xml#L61-L71)

## 性能考量
- 连接池配置：根据并发量调整最大活跃连接、最大空闲、最小空闲与最大等待时间
- 序列化开销：JSON序列化便于跨语言，但有CPU与体积开销，可考虑二进制序列化（需两端一致）
- 命令批量化：批量删除与批量读写可减少网络往返
- 过期策略：为热点数据设置更短过期时间，降低内存占用与GC压力

章节来源
- [application-dev.yml:26-31](file://src/main/resources/application-dev.yml#L26-L31)
- [RedisConfig.java:32-40](file://src/main/java/com/cdut/zhyldocservice/config/RedisConfig.java#L32-L40)

## 故障排查指南
- 启动卡顿：检查Redis连接池等待时间与Redis服务可用性
- 连接失败：确认主机、端口、密码与超时配置
- 操作异常：验证序列化策略与键空间命名规范

章节来源
- [application-dev.yml:19-31](file://src/main/resources/application-dev.yml#L19-L31)

## 结论
本项目通过RedisConfig统一配置RedisTemplate，通过RedisUtil提供简洁易用的缓存能力，并在业务层（认证、医生服务）中广泛应用。当前实现覆盖验证码、Token、登录失败次数与高频数据缓存等典型场景。建议后续补充分布式锁实现、完善集群与监控告警方案，以满足生产级需求。

## 附录
- 配置文件位置与关键项：application.yml与application-dev.yml中包含Redis连接与连接池配置
- 依赖声明：pom.xml中包含spring-boot-starter-data-redis与commons-pool2

章节来源
- [application.yml:22-30](file://src/main/resources/application.yml#L22-L30)
- [application-dev.yml:19-31](file://src/main/resources/application-dev.yml#L19-L31)
- [pom.xml:61-71](file://pom.xml#L61-L71)