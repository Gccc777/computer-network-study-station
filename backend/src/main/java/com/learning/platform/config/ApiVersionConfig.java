package com.learning.platform.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * API版本控制配置
 * 支持通过URL路径进行版本控制
 */
@Configuration
public class ApiVersionConfig implements WebMvcConfigurer {

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        // 暂时禁用API版本前缀，因为与context-path冲突
        // configurer.addPathPrefix("/api/v1", c -> 
        //     c.getPackageName().startsWith("com.learning.platform.controller"));
    }
}
