# JWT令牌工具

<cite>
**本文引用的文件列表**
- [JwtUtil.java](file://src/main/java/com/cdut/zhyldocservice/util/JwtUtil.java)
- [JwtInterceptor.java](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java)
- [WebMvcConfig.java](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java)
- [AuthController.java](file://src/main/java/com/cdut/zhyldocservice/controller/AuthController.java)
- [AuthServiceImpl.java](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java)
- [LoginDTO.java](file://src/main/java/com/cdut/zhyldocservice/dto/LoginDTO.java)
- [LoginVO.java](file://src/main/java/com/cdut/zhyldocservice/vo/LoginVO.java)
- [User.java](file://src/main/java/com/cdut/zhyldocservice/entity/User.java)
- [RedisUtil.java](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java)
- [application.yml](file://src/main/resources/application.yml)
- [GlobalExceptionHandler.java](file://src/main/java/com/cdut/zhyldocservice/exception/GlobalExceptionHandler.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [组件详解](#组件详解)
6. [依赖关系分析](#依赖关系分析)
7. [性能与安全考量](#性能与安全考量)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件面向“JWT令牌工具”的技术文档，围绕以下目标展开：  
- 解释JWT工作原理与在项目中的应用  
- 详述token生成算法、签名机制与有效期管理策略  
- 阐明token解析、用户信息提取与权限验证流程  
- 提供从登录获取token到token验证与刷新的完整使用示例  
- 说明与Spring MVC拦截器的集成方式与安全注意事项  
- 给出token泄露防护、过期处理与性能优化建议  
- 提供常见问题排查与调试技巧  

## 项目结构
该项目采用标准Spring Boot分层架构，JWT相关能力集中在工具类、拦截器与认证流程中，配合全局异常处理与配置类共同构成完整的认证与授权链路。

```mermaid
graph TB
subgraph "配置与拦截"
A["WebMvcConfig<br/>注册拦截器与过滤器"]
B["JwtInterceptor<br/>校验Authorization头与注入用户信息"]
end
subgraph "认证与业务"
C["AuthController<br/>对外暴露登录等接口"]
D["AuthServiceImpl<br/>登录、验证码、密码重置等"]
end
subgraph "工具与实体"
E["JwtUtil<br/>JWT生成/解析/校验"]
F["RedisUtil<br/>验证码/登录失败计数/Token缓存"]
G["User<br/>用户实体"]
H["LoginDTO/LoginVO<br/>登录请求/响应模型"]
end
subgraph "配置"
I["application.yml<br/>JWT密钥、过期时间、HTTP头等"]
J["GlobalExceptionHandler<br/>统一异常处理"]
end
A --> B
C --> D
D --> E
D --> F
B --> E
D --> G
C --> H
A --> I
D --> I
B --> I
D --> J
```

图表来源
- [WebMvcConfig.java:35-53](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L35-L53)
- [JwtInterceptor.java:38-83](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java#L38-L83)
- [AuthController.java:33-37](file://src/main/java/com/cdut/zhyldocservice/controller/AuthController.java#L33-L37)
- [AuthServiceImpl.java:87-160](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java#L87-L160)
- [JwtUtil.java:55-125](file://src/main/java/com/cdut/zhyldocservice/util/JwtUtil.java#L55-L125)
- [RedisUtil.java:196-234](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L196-L234)
- [application.yml:49-55](file://src/main/resources/application.yml#L49-L55)
- [GlobalExceptionHandler.java:44-48](file://src/main/java/com/cdut/zhyldocservice/exception/GlobalExceptionHandler.java#L44-L48)

章节来源
- [WebMvcConfig.java:35-53](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L35-L53)
- [application.yml:49-55](file://src/main/resources/application.yml#L49-L55)

## 核心组件
- JwtUtil：负责JWT的生成、解析、校验以及从token中提取用户信息（用户ID、用户名、角色）。  
- JwtInterceptor：拦截HTTP请求，校验Authorization头格式与token有效性，将用户信息注入到请求属性中，供后续控制器使用。  
- AuthController/AuthServiceImpl：对外提供登录接口，内部完成图形验证码校验、账号状态与密码校验、生成JWT并返回登录结果。  
- RedisUtil：提供验证码、登录失败次数、Token缓存等高频数据的存取与过期控制。  
- application.yml：集中配置JWT密钥、过期时间、HTTP头名称等。  
- GlobalExceptionHandler：统一捕获业务异常并返回标准化结果，避免敏感信息泄露。

章节来源
- [JwtUtil.java:55-125](file://src/main/java/com/cdut/zhyldocservice/util/JwtUtil.java#L55-L125)
- [JwtInterceptor.java:38-83](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java#L38-L83)
- [AuthController.java:33-37](file://src/main/java/com/cdut/zhyldocservice/controller/AuthController.java#L33-L37)
- [AuthServiceImpl.java:87-160](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java#L87-L160)
- [RedisUtil.java:196-234](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L196-L234)
- [application.yml:49-55](file://src/main/resources/application.yml#L49-L55)
- [GlobalExceptionHandler.java:44-48](file://src/main/java/com/cdut/zhyldocservice/exception/GlobalExceptionHandler.java#L44-L48)

## 架构总览
下图展示从客户端发起登录请求到服务端生成JWT并由拦截器进行统一校验的整体流程。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "AuthController"
participant Svc as "AuthServiceImpl"
participant Jwt as "JwtUtil"
participant Inter as "JwtInterceptor"
participant Cfg as "WebMvcConfig"
Client->>Ctrl : "POST /api/auth/login"
Ctrl->>Svc : "login(LoginDTO)"
Svc->>Svc : "图形验证码校验/账号状态/密码校验"
Svc->>Jwt : "generateToken(userId, username, role)"
Jwt-->>Svc : "token字符串"
Svc-->>Ctrl : "LoginVO(token, expiration, ...)"
Ctrl-->>Client : "200 OK + token"
Client->>Ctrl : "携带Authorization : Bearer <token>"
Cfg->>Inter : "拦截所有请求"
Inter->>Jwt : "validateToken(token)"
Jwt-->>Inter : "true/false"
Inter->>Inter : "注入userId/username/role到请求属性"
Inter-->>Client : "放行或401"
```

图表来源
- [AuthController.java:33-37](file://src/main/java/com/cdut/zhyldocservice/controller/AuthController.java#L33-L37)
- [AuthServiceImpl.java:87-160](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java#L87-L160)
- [JwtUtil.java:55-68](file://src/main/java/com/cdut/zhyldocservice/util/JwtUtil.java#L55-L68)
- [JwtInterceptor.java:38-83](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java#L38-L83)
- [WebMvcConfig.java:35-53](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L35-L53)

## 组件详解

### JWT工具类 JwtUtil
- 职责
  - 生成JWT：将用户ID、用户名、角色放入payload，设置签发时间与过期时间，使用HMAC密钥签名并压缩输出。  
  - 解析JWT：使用相同密钥验证签名并解析payload，获取声明信息。  
  - 校验与过期判断：基于过期时间判断token是否有效或已过期。  
  - 提取用户信息：从payload中读取用户ID、用户名(subject)、角色。  
- 关键点
  - 密钥来源于配置文件，初始化时转换为HMAC密钥对象。  
  - 过期时间同样来自配置文件，单位为毫秒。  
  - 使用JJWT库进行构建、解析与签名验证。  

```mermaid
classDiagram
class JwtUtil {
-String secret
-Long expiration
-SecretKey secretKey
+generateToken(userId, username, role) String
+parseToken(token) Claims
+getUserIdFromToken(token) Long
+getUsernameFromToken(token) String
+getRoleFromToken(token) String
+validateToken(token) boolean
+isTokenExpired(token) boolean
}
```

图表来源
- [JwtUtil.java:26-125](file://src/main/java/com/cdut/zhyldocservice/util/JwtUtil.java#L26-L125)

章节来源
- [JwtUtil.java:55-125](file://src/main/java/com/cdut/zhyldocservice/util/JwtUtil.java#L55-L125)
- [application.yml:49-55](file://src/main/resources/application.yml#L49-L55)

### JWT拦截器 JwtInterceptor
- 职责
  - 从请求头Authorization中提取Bearer token。  
  - 调用JwtUtil.validateToken进行有效性校验。  
  - 成功后从token中提取用户ID、用户名、角色，并注入到请求属性中，便于后续控制器直接使用。  
  - 失败时返回401并写入统一JSON响应体。  
- 集成方式
  - 在WebMvcConfig中注册为全局拦截器，排除登录、验证码、Swagger等公开接口与静态资源。  

```mermaid
flowchart TD
Start(["进入拦截器"]) --> GetAuth["读取Authorization头"]
GetAuth --> CheckPrefix{"以Bearer开头？"}
CheckPrefix --> |否| Resp401a["返回401未登录/过期"]
CheckPrefix --> |是| Extract["提取token"]
Extract --> Validate["JwtUtil.validateToken(token)"]
Validate --> Valid{"有效？"}
Valid --> |否| Resp401b["返回401无效/过期"]
Valid --> |是| Parse["解析token获取用户信息"]
Parse --> Inject["注入userId/username/role到请求属性"]
Inject --> Log["记录调试日志"]
Log --> End(["放行"])
Resp401a --> End
Resp401b --> End
```

图表来源
- [JwtInterceptor.java:38-83](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java#L38-L83)
- [WebMvcConfig.java:35-53](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L35-L53)

章节来源
- [JwtInterceptor.java:38-83](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java#L38-L83)
- [WebMvcConfig.java:35-53](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L35-L53)

### 认证流程与控制器
- 登录接口
  - AuthController暴露POST /auth/login，接收LoginDTO，调用AuthService.login并返回Result封装的LoginVO。  
  - LoginVO包含token、过期时间以及根据角色附加的医生/老人相关信息。  
- 登录实现
  - AuthServiceImpl先校验图形验证码，再检查账号锁定状态，随后查询用户并校验密码。  
  - 登录成功后调用JwtUtil生成token，并将token与过期时间写入LoginVO返回。  
  - 同时可结合RedisUtil进行验证码、登录失败次数与账号锁定等控制。  

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "AuthController"
participant Svc as "AuthServiceImpl"
participant Mapper as "UserMapper/Doctor/Elder"
participant Jwt as "JwtUtil"
participant Redis as "RedisUtil"
Client->>Ctrl : "POST /api/auth/login"
Ctrl->>Svc : "login(LoginDTO)"
Svc->>Redis : "verifyCaptcha(captchaKey, captchaCode)"
Svc->>Redis : "hasKey(account : lock : username)?"
Svc->>Mapper : "selectByUsername/selectByPhone"
Svc->>Svc : "校验账号状态/密码"
Svc->>Jwt : "generateToken(userId, username, role)"
Jwt-->>Svc : "token"
Svc-->>Ctrl : "LoginVO(token, expiration, ...)"
Ctrl-->>Client : "200 OK"
```

图表来源
- [AuthController.java:33-37](file://src/main/java/com/cdut/zhyldocservice/controller/AuthController.java#L33-L37)
- [AuthServiceImpl.java:87-160](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java#L87-L160)
- [JwtUtil.java:55-68](file://src/main/java/com/cdut/zhyldocservice/util/JwtUtil.java#L55-L68)
- [RedisUtil.java:232-265](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L232-L265)

章节来源
- [AuthController.java:33-37](file://src/main/java/com/cdut/zhyldocservice/controller/AuthController.java#L33-L37)
- [AuthServiceImpl.java:87-160](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java#L87-L160)
- [LoginDTO.java:11-41](file://src/main/java/com/cdut/zhyldocservice/dto/LoginDTO.java#L11-L41)
- [LoginVO.java:10-56](file://src/main/java/com/cdut/zhyldocservice/vo/LoginVO.java#L10-L56)
- [User.java:11-52](file://src/main/java/com/cdut/zhyldocservice/entity/User.java#L11-L52)

### 配置与安全要点
- JWT配置
  - 密钥与过期时间均来自application.yml；token前缀与HTTP头名称也在此配置。  
- 安全注意
  - Authorization头必须以Bearer开头，拦截器会拒绝非Bearer或缺失的请求。  
  - 全局异常处理器统一返回业务异常，避免敏感信息泄露。  

章节来源
- [application.yml:49-55](file://src/main/resources/application.yml#L49-L55)
- [GlobalExceptionHandler.java:44-48](file://src/main/java/com/cdut/zhyldocservice/exception/GlobalExceptionHandler.java#L44-L48)

## 依赖关系分析
- JwtUtil依赖于JJWT库进行JWT构建与解析，密钥与过期时间来自配置文件。  
- JwtInterceptor依赖JwtUtil进行token校验，并将用户信息注入请求属性。  
- WebMvcConfig注册JwtInterceptor并对公开接口进行排除。  
- AuthServiceImpl依赖JwtUtil生成token，同时使用RedisUtil进行验证码与登录失败控制。  
- AuthController仅作为入口，不直接处理业务细节。  

```mermaid
graph LR
JwtUtil["JwtUtil"] --> JJWT["JJWT库"]
JwtInterceptor["JwtInterceptor"] --> JwtUtil
WebMvcConfig["WebMvcConfig"] --> JwtInterceptor
AuthServiceImpl["AuthServiceImpl"] --> JwtUtil
AuthServiceImpl --> RedisUtil["RedisUtil"]
AuthController["AuthController"] --> AuthServiceImpl
```

图表来源
- [JwtUtil.java:55-125](file://src/main/java/com/cdut/zhyldocservice/util/JwtUtil.java#L55-L125)
- [JwtInterceptor.java:38-83](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java#L38-L83)
- [WebMvcConfig.java:35-53](file://src/main/java/com/cdut/zhyldocservice/config/WebMvcConfig.java#L35-L53)
- [AuthServiceImpl.java:87-160](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java#L87-L160)
- [RedisUtil.java:196-234](file://src/main/java/com/cdut/zhyldocservice/util/RedisUtil.java#L196-L234)
- [AuthController.java:33-37](file://src/main/java/com/cdut/zhyldocservice/controller/AuthController.java#L33-L37)

## 性能与安全考量
- 性能
  - token解析为纯内存计算，开销极低；建议合理设置过期时间以平衡安全性与用户体验。  
  - 可结合Redis缓存短期热点数据，减少重复解析与数据库访问。  
- 安全
  - 密钥需妥善保管，定期轮换；生产环境务必使用强随机密钥。  
  - 严格校验Authorization头格式，拒绝非Bearer请求。  
  - 对异常进行统一处理，避免泄露数据库或系统内部信息。  
- 有效期管理
  - 过期时间在配置文件中集中管理；登录成功时将过期时间返回给前端，便于前端提示与刷新策略制定。  
- 刷新机制
  - 当前实现未内置token刷新接口；如需刷新，可在登录成功时返回新的token或引入refresh token方案（建议在后续版本扩展）。  

章节来源
- [application.yml:49-55](file://src/main/resources/application.yml#L49-L55)
- [GlobalExceptionHandler.java:124-131](file://src/main/java/com/cdut/zhyldocservice/exception/GlobalExceptionHandler.java#L124-L131)

## 故障排查指南
- 401未登录/Token已过期
  - 检查客户端是否正确携带Authorization头且以Bearer开头。  
  - 确认token未过期，必要时重新登录获取新token。  
- Token无效或已过期
  - 核对服务端密钥与客户端是否一致；确认过期时间配置正确。  
  - 查看拦截器日志定位具体失败环节。  
- 登录失败频繁被锁定
  - 检查Redis中是否存在账号锁定键；确认验证码与密码校验逻辑。  
- 参数校验失败
  - 观察全局异常处理器返回的字段级错误信息，修正请求参数。  

章节来源
- [JwtInterceptor.java:44-61](file://src/main/java/com/cdut/zhyldocservice/security/JwtInterceptor.java#L44-L61)
- [AuthServiceImpl.java:94-127](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java#L94-L127)
- [GlobalExceptionHandler.java:79-102](file://src/main/java/com/cdut/zhyldocservice/exception/GlobalExceptionHandler.java#L79-L102)

## 结论
本JWT工具通过简洁的工具类与拦截器实现了“登录签发token、统一校验token、注入用户信息”的完整闭环。配合Redis与全局异常处理，系统在可用性与安全性之间取得良好平衡。建议后续版本补充token刷新与黑名单机制，进一步提升安全与运维体验。

## 附录

### 使用示例（步骤说明）
- 用户登录获取token
  - 调用POST /api/auth/login，传入用户名/手机号、密码、图形验证码及验证码标识。  
  - 成功后返回LoginVO，其中包含token与过期时间。  
- 请求受保护接口
  - 在Authorization头中携带Bearer <token>，拦截器将自动校验并注入用户信息。  
- 刷新机制（建议）
  - 当前未内置刷新接口；可在登录成功时返回新token，或扩展refresh token方案。  

章节来源
- [AuthController.java:33-37](file://src/main/java/com/cdut/zhyldocservice/controller/AuthController.java#L33-L37)
- [AuthServiceImpl.java:87-160](file://src/main/java/com/cdut/zhyldocservice/service/impl/AuthServiceImpl.java#L87-L160)
- [LoginVO.java:10-56](file://src/main/java/com/cdut/zhyldocservice/vo/LoginVO.java#L10-L56)