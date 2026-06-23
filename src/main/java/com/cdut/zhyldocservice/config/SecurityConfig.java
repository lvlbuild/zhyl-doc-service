package com.cdut.zhyldocservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 安全配置类
 *
 * <p><b>【背景说明】</b></p>
 * <p>
 * 引入 spring-boot-starter-security 依赖后，Spring Security 默认会启用"全站拦截"策略：
 * <ul>
 *   <li>所有请求都需要登录认证</li>
 *   <li>自动生成一个随机密码（打印在控制台日志中）</li>
 *   <li>默认用户名为 "user"</li>
 *   <li>展示一个默认的表单登录页面（即浏览器看到的 "Sign in" 页面）</li>
 * </ul>
 * <p>
 * 但本项目采用的是 <b>自定义 JWT 认证机制</b>（由 JwtInterceptor 拦截器处理），
 * 不需要 Spring Security 的默认登录页和默认认证逻辑。
 * 因此，需要通过本配置类"告诉" Spring Security：
 * <pre>
 *   "你不用管了，所有请求直接放行，认证工作交给我的 JWT 拦截器来做。"
 * </pre>
 *
 * <p><b>【生活化比喻】</b></p>
 * <p>
 * 把 Spring Security 想象成大楼门口的保安，默认情况下他会拦住每一个人要求出示证件。
 * 而本配置类相当于物业经理对保安说："不用你拦了，所有人都放进去，
 * 里面每个楼层有自己的前台（JwtInterceptor）会检查他们的门禁卡（JWT Token）。"
 * </p>
 *
 * <p><b>【架构层次说明】</b></p>
 * <pre>
 *   请求流程：
 *   客户端请求 → [CSRF过滤器] → [XSS过滤器] → [SQL注入过滤器]
 *              → Spring Security（本配置放行）
 *              → DispatcherServlet
 *              → JwtInterceptor（JWT令牌验证）
 *              → Controller 业务处理
 * </pre>
 *
 * <p><b>【易错点提醒】</b></p>
 * <ul>
 *   <li>不要删除 spring-boot-starter-security 依赖 —— 项目仍需要它提供的安全基础设施</li>
 *   <li>permitAll() 不代表"没有安全" —— 只是绕过了 Spring Security 的默认拦截，
 *       真正的认证由 JwtInterceptor 负责</li>
 *   <li>CSRF 防护在此处关闭，因为项目使用 JWT（无状态），不依赖 Cookie Session，
 *       且项目已有自定义的 CsrfFilter 处理 CSRF 逻辑</li>
 * </ul>
 *
 * @author ZHYL Team
 * @since 2026-06-23
 * @see com.cdut.zhyldocservice.security.JwtInterceptor 项目自定义的JWT拦截器
 * @see com.cdut.zhyldocservice.config.WebMvcConfig 拦截器和过滤器的注册配置
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * 配置 Spring Security 的安全过滤链
     *
     * <p><b>【方法作用】</b></p>
     * <p>
     * 该方法创建并返回一个 {@link SecurityFilterChain}，定义了 HTTP 请求的安全处理规则。
     * Spring Boot 启动时会自动调用此方法，用返回的配置替代 Security 的默认行为。
     * </p>
     *
     * <p><b>【配置项逐项说明】</b></p>
     * <ul>
     *   <li><b>csrf.disable()</b> —— 关闭 Spring Security 内置的 CSRF 防护。
     *       原因：本项目使用 JWT 无状态认证，不依赖 Cookie/Session，CSRF 攻击主要针对
     *       基于 Cookie 的会话认证，因此此处不需要。项目已有自定义 CsrfFilter 处理相关逻辑。</li>
     *
     *   <li><b>sessionManagement → STATELESS</b> —— 设置会话创建策略为"无状态"。
     *       原因：JWT 认证不依赖服务端 Session，每次请求都携带完整的 Token，
     *       服务端不需要创建和存储 Session 对象，节省服务器内存。</li>
     *
     *   <li><b>authorizeHttpRequests → anyRequest().permitAll()</b> —— 放行所有请求。
     *       原因：将认证权限全部交给下游的 JwtInterceptor 处理，
     *       Spring Security 不再拦截任何请求。这是解决"访问接口弹出默认登录页"的关键配置。</li>
     * </ul>
     *
     * <p><b>【为什么不用 httpBasic() 和 formLogin() 的 disable？】</b></p>
     * <p>
     * 当设置了 anyRequest().permitAll() 后，即使 httpBasic 和 formLogin 保持默认，
     * 也不会触发认证弹窗或登录页，因为所有请求都已被放行。但为了代码语义更清晰，
     * 也可以在链中显式关闭它们：
     * <pre>
     *   http.httpBasic(basic -> basic.disable())
     *       .formLogin(form -> form.disable());
     * </pre>
     * </p>
     *
     * @param http Spring Security 提供的 HTTP 安全构建器，由框架自动注入
     * @return 构建完成的 SecurityFilterChain 实例，Spring 容器会自动注册为过滤器
     * @throws Exception 构建过程中可能抛出的异常
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // ==================== 1. 关闭 CSRF 防护 ====================
                // 本项目使用 JWT 无状态认证，不依赖 Cookie Session，
                // CSRF 攻击主要针对基于 Cookie 的会话认证，此处无需启用。
                // 项目已有自定义 CsrfFilter 处理 CSRF 相关逻辑。
                .csrf(csrf -> csrf.disable())

                // ==================== 2. 设置无状态会话策略 ====================
                // STATELESS 表示服务端不创建 HttpSession，
                // 每次请求都是独立的，认证信息完全由客户端携带的 JWT Token 提供。
                // 这样做的好处：节省服务器内存、天然支持水平扩展（无需 Session 共享）。
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // ==================== 3. 放行所有请求 ====================
                // permitAll() 表示 Spring Security 不拦截任何请求，
                // 所有认证/鉴权工作由下游的 JwtInterceptor 拦截器负责。
                // 注意：这里只是"Spring Security 层面"的放行，
                // 真正的安全校验（Token 验证、权限检查）在 JwtInterceptor 中进行。
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());

        // 构建并返回安全过滤链
        return http.build();
    }
}
