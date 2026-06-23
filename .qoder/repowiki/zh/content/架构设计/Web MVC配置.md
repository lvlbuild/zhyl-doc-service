# Web MVC配置

<cite>
**本文引用的文件列表**
- [WebMvcConfig.java](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java)
- [JwtInterceptor.java](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java)
- [XssFilter.java](file://src/main/java/com/cdut/zhyldocservice/filter/XssFilter.java)
- [SqlInjectionFilter.java](file://src/main/java/com/cdut/zhyldocservice/filter/SqlInjectionFilter.java)
- [CsrfFilter.java](file://src/main/java/com/cdut/zhyldocservice/filter/CsrfFilter.java)
- [JwtUtil.java](file://src/main/java/com/cdut/zhyldocservice/util/JwtUtil.java)
- [application.yml](file://src/main/resources/application.yml)
- [AuthController.java](file://src/main/java/com/cdut/zhyldocservice/controller/AuthController.java)
- [CorsConfig.java](file://src/main/java/com/cdut/zhyldocservice/config/CorsConfig.java)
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
本文件系统性梳理了Web MVC配置模块的设计与实现，重点覆盖以下方面：
- 拦截器注册机制与URL路径匹配规则
- 过滤器链配置与执行顺序
- JWT拦截器工作原理、公开接口排除策略及拦截器优先级
- XSS过滤器、SQL注入过滤器、CSRF过滤器的注册方式与配置要点
- 安全防护机制与请求处理流程的最佳实践与配置示例

## 项目结构
Web MVC配置位于配置包中，围绕拦截器与过滤器两大维度进行安全与请求处理的前置控制。核心文件如下：
- WebMvcConfig：集中管理拦截器与过滤器的注册与匹配规则
- JwtInterceptor：基于Spring MVC拦截器的JWT鉴权
- XssFilter、SqlInjectionFilter、CsrfFilter：三大安全过滤器
- JwtUtil：JWT工具类，支撑拦截器的令牌解析与校验
- application.yml：JWT密钥、过期时间等关键配置项
- AuthController：公开接口示例，体现排除路径策略
- CorsConfig：跨域配置，与拦截器/过滤器协同工作

```mermaid
graph TB
subgraph "Web层配置"
WMC["WebMvcConfig<br/>拦截器与过滤器注册"]
CORS["CorsConfig<br/>跨域配置"]
end
subgraph "安全拦截器"
JWTI["JwtInterceptor<br/>JWT拦截器"]
JWTU["JwtUtil<br/>JWT工具类"]
end
subgraph "安全过滤器"
XSS["XssFilter<br/>XSS过滤器"]
SQLI["SqlInjectionFilter<br/>SQL注入过滤器"]
CSRF["CsrfFilter<br/>CSRF过滤器"]
end
subgraph "控制器"
AUTH["AuthController<br/>公开接口示例"]
end
WMC --> JWTI
WMC --> XSS
WMC --> SQLI
WMC --> CSRF
JWTI --> JWTU
AUTH --> WMC
CORS -.-> WMC
```

图表来源
- [WebMvcConfig.java:34-92](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L34-L92)
- [JwtInterceptor.java:38-83](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java#L38-L83)
- [XssFilter.java:57-68](file://src/main/java/com/cdut/zhyldocservice/filter/XssFilter.java#L57-L68)
- [SqlInjectionFilter.java:64-75](file://src/main/java/com/cdut/zhyldocservice/filter/SqlInjectionFilter.java#L64-L75)
- [CsrfFilter.java:40-68](file://src/main/java/com/cdut/zhyldocservice/filter/CsrfFilter.java#L40-L68)
- [JwtUtil.java:55-125](file://src/main/java/com/cdut/zhyldocservice/util/JwtUtil.java#L55-L125)
- [AuthController.java:33-83](file://src/main/java/com/cdut/zhyldocservice/controller/AuthController.java#L33-L83)
- [CorsConfig.java:20-43](file://src/main/java/com/cdut/zhyldocservice/config/CorsConfig.java#L20-L43)

章节来源
- [WebMvcConfig.java:15-92](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L15-L92)
- [CorsConfig.java:13-43](file://src/main/java/com/cdut/zhyldocservice/config/CorsConfig.java#L13-L43)

## 核心组件
本节聚焦WebMvcConfig作为入口，说明拦截器与过滤器的注册、匹配与优先级安排。

- 拦截器注册
  - 使用拦截器注册表注册JWT拦截器，并对所有请求路径进行拦截
  - 明确排除公开接口与静态资源，避免对登录、验证码、Swagger等路径产生鉴权影响
- 过滤器注册
  - 通过FilterRegistrationBean注册XSS、SQL注入、CSRF过滤器
  - 统一URL模式为全部路径，设置执行顺序（XSS优先，其次SQL注入，最后CSRF）

章节来源
- [WebMvcConfig.java:34-53](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L34-L53)
- [WebMvcConfig.java:58-92](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L58-L92)

## 架构总览
下图展示从客户端到控制器的请求流经拦截器与过滤器的完整路径，以及JWT拦截器如何在进入控制器前完成鉴权与上下文注入。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Filter_XSS as "XssFilter"
participant Filter_SQL as "SqlInjectionFilter"
participant Filter_CSRF as "CsrfFilter"
participant Interceptor as "JwtInterceptor"
participant Controller as "AuthController"
Client->>Filter_XSS : "HTTP请求"
Filter_XSS->>Filter_SQL : "转发已清理XSS"
Filter_SQL->>Filter_CSRF : "转发已清理SQL注入"
Filter_CSRF->>Interceptor : "转发GET/HEAD/OPTIONS返回CSRF Token"
alt 非安全方法且缺少CSRF Token
Interceptor-->>Client : "记录警告当前为宽松模式"
else 已通过CSRF检查
Interceptor->>Interceptor : "提取Authorization头"
Interceptor->>Interceptor : "校验JWT有效性"
Interceptor-->>Controller : "注入用户信息userId/username/role"
Controller-->>Client : "业务响应"
end
```

图表来源
- [WebMvcConfig.java:34-53](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L34-L53)
- [JwtInterceptor.java:38-83](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java#L38-L83)
- [XssFilter.java:57-68](file://src/main/java/com/cdut/zhyldocservice/filter/XssFilter.java#L57-L68)
- [SqlInjectionFilter.java:64-75](file://src/main/java/com/cdut/zhyldocservice/filter/SqlInjectionFilter.java#L64-L75)
- [CsrfFilter.java:40-68](file://src/main/java/com/cdut/zhyldocservice/filter/CsrfFilter.java#L40-L68)
- [AuthController.java:33-83](file://src/main/java/com/cdut/zhyldocservice/controller/AuthController.java#L33-L83)

## 详细组件分析

### JWT拦截器（JwtInterceptor）
- 设计目标
  - 在进入控制器前校验JWT令牌的有效性与时效性
  - 将用户身份信息注入请求属性，供后续业务逻辑使用
- 关键行为
  - 从请求头Authorization中提取Bearer Token
  - 调用JWT工具类进行解析与校验
  - 成功时将用户ID、用户名、角色写入请求属性；失败时返回401并终止后续处理
- 排除策略
  - WebMvcConfig明确排除登录、找回密码、验证码、静态资源与API文档路径
  - 因此这些公开接口不会被JWT拦截器拦截，便于用户在未登录状态下访问

```mermaid
flowchart TD
Start(["进入preHandle"]) --> GetHeader["读取Authorization头"]
GetHeader --> HasBearer{"以Bearer开头？"}
HasBearer --> |否| Unauthorized["返回401并终止"]
HasBearer --> |是| ExtractToken["提取Token"]
ExtractToken --> Validate["调用JwtUtil.validateToken"]
Validate --> Valid{"Token有效？"}
Valid --> |否| Unauthorized
Valid --> |是| ParseClaims["解析用户信息(userId/username/role)"]
ParseClaims --> Inject["注入请求属性"]
Inject --> LogPass["记录调试日志"]
LogPass --> End(["放行"])
Unauthorized --> End
```

图表来源
- [JwtInterceptor.java:38-83](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java#L38-L83)
- [JwtUtil.java:75-125](file://src/main/java/com/cdut/zhyldocservice/util/JwtUtil.java#L75-L125)

章节来源
- [JwtInterceptor.java:12-83](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java#L12-L83)
- [WebMvcConfig.java:34-53](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L34-L53)

### XSS过滤器（XssFilter）
- 设计目标
  - 防范跨站脚本攻击，清理潜在恶意输入
- 关键行为
  - 通过HttpServletRequestWrapper重写getParameter/getParameterValues/getHeader
  - 使用预定义的正则集合过滤常见XSS模式（如script标签、事件处理器、javascript协议等）
  - 对HTML特殊字符进行实体编码，降低XSS风险
- 执行位置
  - 作为第一个过滤器执行，确保后续过滤器与拦截器接收的是已清洗的参数

```mermaid
flowchart TD
Enter(["进入doFilter"]) --> WrapReq["包装HttpServletRequest"]
WrapReq --> Chain["调用FilterChain.doFilter"]
Chain --> Exit(["返回响应"])
```

图表来源
- [XssFilter.java:57-68](file://src/main/java/com/cdut/zhyldocservice/filter/XssFilter.java#L57-L68)
- [XssFilter.java:73-137](file://src/main/java/com/cdut/zhyldocservice/filter/XssFilter.java#L73-L137)

章节来源
- [XssFilter.java:12-137](file://src/main/java/com/cdut/zhyldocservice/filter/XssFilter.java#L12-L137)

### SQL注入过滤器（SqlInjectionFilter）
- 设计目标
  - 检测并清理潜在SQL注入攻击特征
- 关键行为
  - 通过HttpServletRequestWrapper重写参数读取方法
  - 使用正则匹配常见SQL注入模式（如UNION、SELECT、INSERT、DROP、EXEC等）
  - 对命中规则的参数进行替换处理并记录告警日志
- 执行位置
  - 在XSS之后、CSRF之前执行，确保参数既已清洗XSS又未被SQL注入污染

```mermaid
flowchart TD
Enter(["进入doFilter"]) --> WrapReq["包装HttpServletRequest"]
WrapReq --> Chain["调用FilterChain.doFilter"]
Chain --> Exit(["返回响应"])
```

图表来源
- [SqlInjectionFilter.java:64-75](file://src/main/java/com/cdut/zhyldocservice/filter/SqlInjectionFilter.java#L64-L75)
- [SqlInjectionFilter.java:80-140](file://src/main/java/com/cdut/zhyldocservice/filter/SqlInjectionFilter.java#L80-L140)

章节来源
- [SqlInjectionFilter.java:12-140](file://src/main/java/com/cdut/zhyldocservice/filter/SqlInjectionFilter.java#L12-L140)

### CSRF过滤器（CsrfFilter）
- 设计目标
  - 防范跨站请求伪造，对非安全方法进行Token校验
- 关键行为
  - GET/HEAD/OPTIONS等安全方法直接生成CSRF Token并写入响应头
  - 对POST/PUT/DELETE等修改数据的方法，记录缺失Token的日志（当前为宽松模式）
  - 可通过解除注释实现严格模式（返回403）
- 执行位置
  - 在SQL注入之后、拦截器之前执行，确保拦截器收到的请求已具备CSRF上下文

```mermaid
flowchart TD
Enter(["进入doFilter"]) --> MethodCheck{"是否安全方法？"}
MethodCheck --> |是| GenToken["生成CSRF Token并写入响应头"]
GenToken --> Chain["继续过滤链"]
MethodCheck --> |否| ReadToken["读取请求头X-CSRF-TOKEN"]
ReadToken --> HasToken{"是否存在Token？"}
HasToken --> |否| Warn["记录警告当前为宽松模式"]
HasToken --> |是| Chain
Chain --> Exit(["返回响应"])
```

图表来源
- [CsrfFilter.java:40-68](file://src/main/java/com/cdut/zhyldocservice/filter/CsrfFilter.java#L40-L68)
- [CsrfFilter.java:78-92](file://src/main/java/com/cdut/zhyldocservice/filter/CsrfFilter.java#L78-L92)

章节来源
- [CsrfFilter.java:12-92](file://src/main/java/com/cdut/zhyldocservice/filter/CsrfFilter.java#L12-L92)

### 过滤器链与拦截器执行顺序
- 过滤器链顺序
  - XSS过滤器（order=1）→ SQL注入过滤器（order=2）→ CSRF过滤器（order=3）
  - 该顺序确保先做XSS清洗，再做SQL注入检测，最后进行CSRF上下文准备
- 拦截器执行时机
  - 在过滤器链之后、控制器之前执行
  - 仅对未被排除的路径生效（见下节“URL路径匹配规则”）

章节来源
- [WebMvcConfig.java:58-92](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L58-L92)

### URL路径匹配规则与排除策略
- 拦截器匹配
  - 拦截所有路径（/**），但明确排除以下路径：
    - 认证相关：登录、找回密码、发送短信验证码、图形验证码、验证码校验
    - 静态资源：/static/**、/swagger-ui/**、/swagger-resources/**、/v3/api-docs/**
- 控制器示例
  - AuthController下的接口路径与排除规则一致，确保公开接口不受JWT拦截器影响

章节来源
- [WebMvcConfig.java:34-53](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L34-L53)
- [AuthController.java:22-83](file://src/main/java/com/cdut/zhyldocservice/controller/AuthController.java#L22-L83)

### 跨域配置（CorsConfig）
- 设计目标
  - 允许前端跨域访问后端API，支持Cookie与自定义请求头
- 关键配置
  - 允许任意源、任意方法、任意请求头
  - 预检请求有效期为1小时
- 与拦截器/过滤器的关系
  - 跨域预检请求（OPTIONS）属于安全方法，受CSRF过滤器宽松处理

章节来源
- [CorsConfig.java:20-43](file://src/main/java/com/cdut/zhyldocservice/config/CorsConfig.java#L20-L43)

## 依赖关系分析
- 组件耦合
  - WebMvcConfig集中管理拦截器与过滤器，低耦合高内聚
  - JwtInterceptor依赖JwtUtil进行令牌解析与校验
  - 过滤器均采用Servlet标准接口，独立性强
- 外部依赖
  - JWT工具依赖配置文件中的密钥与过期时间
  - 过滤器依赖正则表达式进行攻击特征匹配

```mermaid
graph LR
WMC["WebMvcConfig"] --> JWTI["JwtInterceptor"]
WMC --> XSS["XssFilter"]
WMC --> SQLI["SqlInjectionFilter"]
WMC --> CSRF["CsrfFilter"]
JWTI --> JWTU["JwtUtil"]
XSS --> |包装请求| Req["HttpServletRequestWrapper"]
SQLI --> |包装请求| Req
CSRF --> |生成Token| Resp["响应头"]
```

图表来源
- [WebMvcConfig.java:22-32](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L22-L32)
- [JwtInterceptor.java:20-21](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java#L20-L21)
- [JwtUtil.java:26-33](file://src/main/java/com/cdut/zhyldocservice/util/JwtUtil.java#L26-L33)
- [XssFilter.java:73-137](file://src/main/java/com/cdut/zhyldocservice/filter/XssFilter.java#L73-L137)
- [SqlInjectionFilter.java:80-140](file://src/main/java/com/cdut/zhyldocservice/filter/SqlInjectionFilter.java#L80-L140)
- [CsrfFilter.java:40-68](file://src/main/java/com/cdut/zhyldocservice/filter/CsrfFilter.java#L40-L68)

## 性能考量
- 过滤器链顺序优化
  - XSS与SQL注入过滤器顺序固定，避免重复扫描与多次包装
- 拦截器匹配范围
  - 使用通配符拦截所有路径，建议结合业务场景细化匹配，减少不必要的鉴权开销
- 正则匹配复杂度
  - 过滤器内部使用固定数量的正则表达式，整体复杂度可控；建议定期评估新增规则对性能的影响
- 日志级别
  - 生产环境建议调整日志级别，避免频繁告警影响吞吐

## 故障排查指南
- JWT拦截器问题
  - 症状：401未授权
  - 排查：确认Authorization头格式是否为Bearer Token；检查令牌是否过期；核对密钥与过期时间配置
- XSS/SQL注入过滤器问题
  - 症状：参数被异常清洗或业务逻辑异常
  - 排查：检查过滤器正则规则是否过于严格；确认包装器是否正确覆盖所有参数读取方法
- CSRF过滤器问题
  - 症状：日志出现CSRF Token缺失警告
  - 排查：确认非安全方法是否正确携带X-CSRF-TOKEN；必要时启用严格模式
- 公开接口无法访问
  - 症状：登录/验证码等接口被拦截
  - 排查：核对WebMvcConfig排除路径与控制器路径是否一致

章节来源
- [JwtInterceptor.java:38-83](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java#L38-L83)
- [XssFilter.java:57-68](file://src/main/java/com/cdut/zhyldocservice/filter/XssFilter.java#L57-L68)
- [SqlInjectionFilter.java:64-75](file://src/main/java/com/cdut/zhyldocservice/filter/SqlInjectionFilter.java#L64-L75)
- [CsrfFilter.java:40-68](file://src/main/java/com/cdut/zhyldocservice/filter/CsrfFilter.java#L40-L68)
- [WebMvcConfig.java:34-53](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L34-L53)

## 结论
Web MVC配置模块通过拦截器与过滤器的协同，构建了从请求进入到控制器之前的三层安全防线：
- XSS过滤器负责输入清洗
- SQL注入过滤器负责攻击特征检测
- CSRF过滤器负责上下文准备与宽松/严格模式切换
- JWT拦截器负责身份鉴权与上下文注入

配合明确的URL路径匹配与排除策略，既能保障业务安全性，又能维持公开接口的可用性。建议在生产环境中根据业务需求进一步细化匹配规则与日志策略。

## 附录

### 配置示例与最佳实践
- JWT配置（application.yml）
  - 密钥与过期时间：用于生成与校验令牌
  - 请求头字段与前缀：与拦截器Authorization头解析保持一致
- 过滤器注册（WebMvcConfig）
  - 统一URL模式与执行顺序：确保XSS→SQL注入→CSRF的顺序
  - 明确排除路径：登录、验证码、静态资源、API文档
- 最佳实践
  - 严格模式下的CSRF：在需要时启用严格模式，拒绝缺失Token的请求
  - 日志分级：生产环境降低告警频率，保留关键错误日志
  - 规则维护：定期更新XSS/SQL注入正则，平衡安全与兼容性

章节来源
- [application.yml:74-84](file://src/main/resources/application.yml#L74-L84)
- [WebMvcConfig.java:58-92](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L58-L92)