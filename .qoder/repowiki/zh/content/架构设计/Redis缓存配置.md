# Redis缓存配置

<cite>
**本文档引用的文件**
- [RedisConfig.java](file://src/main/java/com/cdut/zhyldocservice/config/RedisConfig.java)
- [RedisUtil.java](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java)
- [application.yml](file://src/main/resources/application.yml)
- [application-dev.yml](file://src/main/resources/application-dev.yml)
- [AuthServiceImpl.java](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java)
- [AuthController.java](file://src/main/java/com/cdut/zhyldocservice/controller/AuthController.java)
- [JwtInterceptor.java](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java)
- [JwtUtil.java](file://src/main/java/com/cdut/zhyldocservice/util/JwtUtil.java)
- [pom.xml](file://pom.xml)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构概览](#架构概览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能考虑](#性能考虑)
8. [故障排除指南](#故障排除指南)
9. [结论](#结论)

## 简介

本项目基于Spring Boot构建的智慧医养系统，采用Redis作为主要缓存解决方案。Redis在系统中承担着多重关键职责：会话管理、验证码存储、权限控制、高频数据缓存等。本文档将深入分析Redis缓存配置模块的设计与实现，涵盖连接配置、序列化方式、超时设置、集群配置等参数，以及RedisTemplate的配置和使用方式。

## 项目结构

智慧医养系统的Redis缓存配置模块主要分布在以下位置：

```mermaid
graph TB
subgraph "配置层"
RC[RedisConfig.java<br/>Redis配置类]
AC[application.yml<br/>主配置文件]
ADC[application-dev.yml<br/>开发环境配置]
end
subgraph "工具层"
RU[RedisUtil.java<br/>Redis工具类]
JU[JwtUtil.java<br/>JWT工具类]
end
subgraph "业务层"
AS[AuthServiceImpl.java<br/>认证服务实现]
ACtrl[AuthController.java<br/>认证控制器]
JI[JwtInterceptor.java<br/>JWT拦截器]
end
subgraph "依赖层"
POM[pom.xml<br/>Maven依赖配置]
end
RC --> RU
AC --> RC
ADC --> RC
AS --> RU
ACtrl --> AS
JI --> JU
POM --> RC
```

**图表来源**
- [RedisConfig.java:1-45](file://src/main/java/com/cdut/zhyldocservice/config/RedisConfig.java#L1-L45)
- [RedisUtil.java:1-306](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L1-L306)
- [application.yml:1-84](file://src/main/resources/application.yml#L1-L84)

**章节来源**
- [RedisConfig.java:1-45](file://src/main/java/com/cdut/zhyldocservice/config/RedisConfig.java#L1-L45)
- [application.yml:1-84](file://src/main/resources/application.yml#L1-L84)
- [application-dev.yml:1-86](file://src/main/resources/application-dev.yml#L1-L86)

## 核心组件

### Redis配置类

Redis配置类负责定义RedisTemplate的序列化策略和连接参数：

```mermaid
classDiagram
class RedisConfig {
+redisTemplate(connectionFactory) RedisTemplate~String,Object~
-StringRedisSerializer stringSerializer
-GenericJackson2JsonRedisSerializer jsonSerializer
}
class RedisTemplate {
+setKeySerializer(serializer)
+setValueSerializer(serializer)
+setHashKeySerializer(serializer)
+setHashValueSerializer(serializer)
+afterPropertiesSet()
}
class StringRedisSerializer {
+serialize(String)
+deserialize(byte[])
}
class GenericJackson2JsonRedisSerializer {
+serialize(Object)
+deserialize(byte[])
}
RedisConfig --> RedisTemplate : "创建"
RedisTemplate --> StringRedisSerializer : "使用"
RedisTemplate --> GenericJackson2JsonRedisSerializer : "使用"
```

**图表来源**
- [RedisConfig.java:27-44](file://src/main/java/com/cdut/zhyldocservice/config/RedisConfig.java#L27-L44)

### Redis工具类

Redis工具类提供了丰富的缓存操作方法，支持多种业务场景：

```mermaid
classDiagram
class RedisUtil {
-RedisTemplate~String,Object~ redisTemplate
-String CAPTCHA_PREFIX
-String TOKEN_PREFIX
-String LOGIN_FAIL_PREFIX
+set(key, value)
+set(key, value, timeout, unit)
+get(key)
+get(key, clazz)
+saveCaptcha(phone, code)
+getToken(userId)
+saveToken(userId, token)
+incrementLoginFailCount(username)
+getOrLoad(key, expireTime, unit, loader)
}
class ValueOperations {
+set(key, value)
+get(key)
+increment(key, delta)
}
RedisUtil --> RedisTemplate : "依赖"
RedisTemplate --> ValueOperations : "提供"
```

**图表来源**
- [RedisUtil.java:16-306](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L16-L306)

**章节来源**
- [RedisConfig.java:27-44](file://src/main/java/com/cdut/zhyldocservice/config/RedisConfig.java#L27-L44)
- [RedisUtil.java:16-306](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L16-L306)

## 架构概览

智慧医养系统的Redis缓存架构采用分层设计，确保不同业务场景的缓存需求得到满足：

```mermaid
graph TB
subgraph "客户端层"
API[API网关]
WEB[Web应用]
end
subgraph "业务逻辑层"
AUTH[认证服务]
CACHE[缓存服务]
DB[数据库层]
end
subgraph "缓存层"
REDIS[(Redis服务器)]
POOL[连接池]
end
subgraph "配置层"
CONFIG[Redis配置]
SERIALIZER[序列化器]
TIMEOUT[超时设置]
end
API --> AUTH
WEB --> AUTH
AUTH --> CACHE
CACHE --> REDIS
REDIS --> POOL
CONFIG --> SERIALIZER
CONFIG --> TIMEOUT
SERIALIZER --> CACHE
TIMEOUT --> CACHE
```

**图表来源**
- [AuthServiceImpl.java:87-160](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java#L87-L160)
- [RedisConfig.java:27-44](file://src/main/java/com/cdut/zhyldocservice/config/RedisConfig.java#L27-L44)

## 详细组件分析

### Redis连接配置

系统采用Lettuce连接池进行Redis连接管理，配置参数如下：

| 配置项 | 开发环境值 | 生产环境值 | 说明 |
|--------|------------|------------|------|
| host | localhost | 服务器地址 | Redis服务器主机名或IP |
| port | 6379 | 6379 | Redis服务器端口 |
| password | 空 | 密码 | 认证密码 |
| database | 0 | 数据库索引 | 选择数据库实例 |
| timeout | 5000ms | 超时时间 | 连接超时设置 |
| pool.max-active | 8 | 最大连接数 | 连接池最大活跃连接 |
| pool.max-idle | 8 | 最大空闲连接 | 连接池最大空闲连接 |
| pool.min-idle | 0 | 最小空闲连接 | 连接池最小空闲连接 |
| pool.max-wait | 5000ms | 最大等待时间 | 获取连接最大等待时间 |

**章节来源**
- [application-dev.yml:19-32](file://src/main/resources/application-dev.yml#L19-L32)
- [application.yml:22-30](file://src/main/resources/application.yml#L22-L30)

### 序列化配置

系统采用混合序列化策略，确保数据的高效存储和传输：

```mermaid
sequenceDiagram
participant Client as 客户端
participant Config as RedisConfig
participant Template as RedisTemplate
participant Serializer as 序列化器
Client->>Config : 创建RedisTemplate
Config->>Template : new RedisTemplate()
Config->>Template : setKeySerializer(StringRedisSerializer)
Config->>Template : setValueSerializer(GenericJackson2JsonRedisSerializer)
Config->>Template : setHashKeySerializer(StringRedisSerializer)
Config->>Template : setHashValueSerializer(GenericJackson2JsonRedisSerializer)
Template->>Serializer : 序列化键值对
Serializer-->>Template : 返回字节数组
Template-->>Client : 返回配置完成的模板
```

**图表来源**
- [RedisConfig.java:27-44](file://src/main/java/com/cdut/zhyldocservice/config/RedisConfig.java#L27-L44)

**章节来源**
- [RedisConfig.java:27-44](file://src/main/java/com/cdut/zhyldocservice/config/RedisConfig.java#L27-L44)

### 缓存策略设计

系统实现了多种缓存策略，针对不同的业务场景：

#### 1. 验证码缓存策略

验证码缓存采用短生命周期设计，确保安全性：

| 缓存类型 | 键前缀 | 过期时间 | 存储格式 | 用途 |
|----------|--------|----------|----------|------|
| 图形验证码 | captcha: | 5分钟 | 字符串 | 登录图形验证码 |
| 短信验证码 | sms:code: | 5分钟 | 字符串 | 手机短信验证码 |
| 登录失败次数 | login:fail: | 30分钟 | 整数计数器 | 登录安全防护 |

#### 2. 会话管理策略

Token缓存采用长生命周期设计，结合JWT机制：

| 缓存类型 | 键前缀 | 过期时间 | 存储格式 | 用途 |
|----------|--------|----------|----------|------|
| 用户Token | token: | 24小时 | JWT字符串 | 用户身份认证 |
| 账号锁定 | account:lock: | 30分钟 | 锁定标记 | 登录频率限制 |

#### 3. 高频数据缓存策略

系统提供通用的高频数据缓存机制：

```mermaid
flowchart TD
Start([开始缓存操作]) --> CheckCache["检查缓存是否存在"]
CheckCache --> CacheExists{"缓存存在？"}
CacheExists --> |是| ReturnCache["返回缓存数据"]
CacheExists --> |否| LoadData["调用数据加载器"]
LoadData --> DataLoaded{"数据加载成功？"}
DataLoaded --> |否| ReturnNull["返回null"]
DataLoaded --> |是| SaveCache["保存到Redis缓存"]
SaveCache --> SetExpire["设置过期时间"]
SetExpire --> ReturnData["返回数据"]
ReturnCache --> End([结束])
ReturnData --> End
ReturnNull --> End
```

**图表来源**
- [RedisUtil.java:294-305](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L294-L305)

**章节来源**
- [RedisUtil.java:21-61](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L21-L61)
- [RedisUtil.java:165-284](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L165-L284)
- [RedisUtil.java:286-305](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L286-L305)

### 认证流程中的Redis应用

系统在认证流程中充分利用Redis缓存提升性能和安全性：

```mermaid
sequenceDiagram
participant Client as 客户端
participant Controller as AuthController
participant Service as AuthServiceImpl
participant Redis as Redis缓存
participant DB as 数据库
participant JWT as JWT工具
Client->>Controller : POST /auth/login
Controller->>Service : login(loginDTO)
Service->>Redis : 验证图形验证码
Redis-->>Service : 验证结果
Service->>Redis : 检查账号锁定状态
Redis-->>Service : 锁定状态
Service->>DB : 查询用户信息
DB-->>Service : 用户数据
Service->>Service : 验证密码
Service->>JWT : 生成JWT令牌
JWT-->>Service : JWT字符串
Service->>Redis : 保存用户Token
Redis-->>Service : 缓存成功
Service-->>Controller : 登录结果
Controller-->>Client : 登录响应
```

**图表来源**
- [AuthController.java:33-37](file://src/main/java/com/cdut/zhyldocservice/controller/AuthController.java#L33-L37)
- [AuthServiceImpl.java:87-160](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java#L87-L160)

**章节来源**
- [AuthController.java:33-37](file://src/main/java/com/cdut/zhyldocservice/controller/AuthController.java#L33-L37)
- [AuthServiceImpl.java:87-160](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java#L87-L160)

### 权限拦截中的Redis应用

JWT拦截器在请求处理过程中验证用户权限：

```mermaid
flowchart TD
Request[HTTP请求到达] --> GetToken[提取Authorization头]
GetToken --> ValidateFormat{"Token格式正确？"}
ValidateFormat --> |否| Unauthorized[返回401未授权]
ValidateFormat --> |是| ParseToken[解析JWT令牌]
ParseToken --> ValidateToken{"Token有效？"}
ValidateToken --> |否| Unauthorized
ValidateToken --> |是| ExtractInfo[提取用户信息]
ExtractInfo --> SetAttributes[设置请求属性]
SetAttributes --> Next[继续处理请求]
Unauthorized --> End[结束]
Next --> End
```

**图表来源**
- [JwtInterceptor.java:38-83](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java#L38-L83)

**章节来源**
- [JwtInterceptor.java:38-83](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java#L38-L83)

## 依赖关系分析

系统对Redis的依赖关系清晰明确，各组件职责分工明确：

```mermaid
graph TB
subgraph "外部依赖"
SPRING[Spring Boot Data Redis]
JACKSON[JACKSON]
COMMONS_POOL[Apache Commons Pool2]
end
subgraph "核心组件"
RC[RedisConfig]
RU[RedisUtil]
RT[RedisTemplate]
RS[StringRedisSerializer]
JS[GenericJackson2JsonRedisSerializer]
end
subgraph "业务组件"
AS[AuthServiceImpl]
AC[AuthController]
JI[JwtInterceptor]
JU[JwtUtil]
end
SPRING --> RC
JACKSON --> JS
COMMONS_POOL --> RC
RC --> RT
RC --> RS
RC --> JS
RT --> RU
RU --> AS
AS --> AC
JI --> JU
JU --> AS
```

**图表来源**
- [pom.xml:61-71](file://pom.xml#L61-L71)
- [RedisConfig.java:1-13](file://src/main/java/com/cdut/zhyldocservice/config/RedisConfig.java#L1-L13)

**章节来源**
- [pom.xml:61-71](file://pom.xml#L61-L71)
- [RedisConfig.java:1-13](file://src/main/java/com/cdut/zhyldocservice/config/RedisConfig.java#L1-L13)

## 性能考虑

### 连接池优化

系统采用Lettuce连接池配置，确保高并发场景下的性能表现：

- **最大活跃连接**: 8个，平衡内存使用和并发能力
- **最大空闲连接**: 8个，保持连接复用效率
- **最小空闲连接**: 0个，按需创建连接
- **最大等待时间**: 5000ms，避免长时间阻塞

### 序列化性能

混合序列化策略在性能和兼容性之间取得平衡：

- **键序列化**: StringRedisSerializer，简单高效
- **值序列化**: GenericJackson2JsonRedisSerializer，支持复杂对象
- **哈希序列化**: 统一使用JSON序列化，保证一致性

### 缓存策略优化

针对不同业务场景的缓存策略设计：

- **短期缓存**: 验证码类数据5分钟过期，确保安全性
- **中期缓存**: Token类数据24小时过期，平衡安全性和用户体验
- **长期缓存**: 高频数据使用getOrLoad模式，按需加载和更新

## 故障排除指南

### 常见问题及解决方案

#### 1. Redis连接失败

**症状**: 应用启动时报Redis连接异常

**可能原因**:
- Redis服务器未启动
- 网络连接异常
- 认证密码错误
- 端口配置错误

**解决步骤**:
1. 检查Redis服务状态
2. 验证网络连通性
3. 确认配置文件中的连接参数
4. 检查防火墙设置

#### 2. 缓存数据过期问题

**症状**: 缓存数据提前过期或无法正常更新

**可能原因**:
- 过期时间设置不当
- 并发访问导致的数据竞争
- 序列化/反序列化异常

**解决步骤**:
1. 检查各业务场景的过期时间设置
2. 确认并发访问的原子性
3. 验证序列化配置的一致性

#### 3. 内存使用过高

**症状**: Redis内存占用持续增长

**可能原因**:
- 缓存数据清理不及时
- 过期时间设置不合理
- 内存泄漏

**解决步骤**:
1. 分析缓存数据的生命周期
2. 调整过期时间策略
3. 实施定期清理机制

**章节来源**
- [RedisUtil.java:134-145](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L134-L145)
- [application-dev.yml:19-32](file://src/main/resources/application-dev.yml#L19-L32)

## 结论

本项目的Redis缓存配置模块设计合理，实现了以下目标：

1. **功能完整性**: 覆盖了会话管理、验证码存储、权限控制、高频数据缓存等核心场景
2. **性能优化**: 采用合适的序列化策略和连接池配置，确保高并发场景下的稳定运行
3. **可维护性**: 清晰的分层架构和模块化设计，便于后续扩展和维护
4. **安全性**: 合理的过期时间和安全策略，保障系统安全

通过合理的缓存策略设计和配置优化，系统能够在保证性能的同时，提供可靠的缓存服务，为智慧医养系统的稳定运行奠定坚实基础。