package com.cdut.zhyldocservice.config;

import com.github.pagehelper.PageInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Properties;

/**
 * MyBatis 配置类
 * 配置分页插件
 */
@Configuration
public class MyBatisConfig {

    /**
     * 配置 PageHelper 分页插件
     */
    @Bean
    public PageInterceptor pageInterceptor() {
        PageInterceptor interceptor = new PageInterceptor();
        Properties properties = new Properties();
        // 数据库方言
        properties.setProperty("helperDialect", "mysql");
        // 合理化分页参数（pageNum <= 0 时会查询第一页，pageNum > pages 会查询最后一页）
        properties.setProperty("reasonable", "true");
        // 支持通过 Mapper 接口参数来传递分页参数
        properties.setProperty("supportMethodsArguments", "true");
        // 总是返回 PageInfo 类型
        properties.setProperty("returnPageInfo", "check");
        interceptor.setProperties(properties);
        return interceptor;
    }
}
