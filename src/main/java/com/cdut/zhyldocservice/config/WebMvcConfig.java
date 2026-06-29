package com.cdut.zhyldocservice.config;

import com.cdut.zhyldocservice.filter.CsrfFilter;
import com.cdut.zhyldocservice.filter.SqlInjectionFilter;
import com.cdut.zhyldocservice.filter.XssFilter;
import com.cdut.zhyldocservice.security.JwtInterceptor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import jakarta.annotation.Resource;

/**
 * WebMvc配置类
 * 配置拦截器和过滤器
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    
    @Resource
    private JwtInterceptor jwtInterceptor;
    
    @Resource
    private XssFilter xssFilter;
    
    @Resource
    private SqlInjectionFilter sqlInjectionFilter;
    
    @Resource
    private CsrfFilter csrfFilter;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册JWT拦截器
        registry.addInterceptor(jwtInterceptor)
                // 拦截所有请求
                .addPathPatterns("/**")
                // 排除登录、找回密码、验证码等公开接口
                .excludePathPatterns(
                        "/",
                        "/error",
                        "/auth/login",
                        "/auth/register",
                        "/auth/reset-password",
                        "/auth/send-sms-code",
                        "/auth/captcha",
                        "/auth/verify-captcha",
                        // 文件预览接口
                        "/file/view/**",
                        // Static resources
                        "/static/**",
                        "/swagger-ui/**",
                        "/swagger-resources/**",
                        "/v3/api-docs/**"
                );
    }
    
    /**
     * 注册XSS过滤器
     */
    @Bean
    public FilterRegistrationBean<XssFilter> xssFilterRegistration() {
        FilterRegistrationBean<XssFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(xssFilter);
        registration.addUrlPatterns("/*");
        registration.setName("xssFilter");
        registration.setOrder(1);
        return registration;
    }
    
    /**
     * 注册SQL注入过滤器
     */
    @Bean
    public FilterRegistrationBean<SqlInjectionFilter> sqlInjectionFilterRegistration() {
        FilterRegistrationBean<SqlInjectionFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(sqlInjectionFilter);
        registration.addUrlPatterns("/*");
        registration.setName("sqlInjectionFilter");
        registration.setOrder(2);
        return registration;
    }
    
    /**
     * 注册CSRF过滤器
     */
    @Bean
    public FilterRegistrationBean<CsrfFilter> csrfFilterRegistration() {
        FilterRegistrationBean<CsrfFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(csrfFilter);
        registration.addUrlPatterns("/*");
        registration.setName("csrfFilter");
        registration.setOrder(3);
        return registration;
    }
}