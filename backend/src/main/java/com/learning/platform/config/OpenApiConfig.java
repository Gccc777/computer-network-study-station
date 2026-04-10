package com.learning.platform.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI (Swagger) 配置
 * 配置API文档的基本信息、安全认证等
 */
@Configuration
public class OpenApiConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(apiInfo())
                .servers(List.of(
                    new Server()
                        .url("http://localhost:" + serverPort)
                        .description("本地开发环境"),
                    new Server()
                        .url("https://api.learning-platform.com")
                        .description("生产环境")
                ))
                .components(new Components()
                    .addSecuritySchemes("bearer-jwt", securityScheme()))
                .addSecurityItem(new SecurityRequirement().addList("bearer-jwt"));
    }

    /**
     * API基本信息
     */
    private Info apiInfo() {
        return new Info()
                .title("计算机网络与信息安全课程智能体平台 API")
                .description("""
                    # 平台简介
                    
                    计算机网络与信息安全课程智能体是一个面向本科生的在线学习平台，提供：
                    - 📚 知识图谱可视化学习
                    - 🧪 虚拟实验环境
                    - 🤖 AI智能评测
                    - 📊 个性化学习推荐
                    - 📈 数据分析与可视化
                    
                    ## 认证说明
                    
                    大部分API需要JWT认证。请先调用 `/api/v1/auth/login` 获取token，
                    然后在请求头中添加：`Authorization: Bearer {token}`
                    
                    ## 响应格式
                    
                    所有API响应遵循统一格式：
                    ```json
                    {
                      "code": 200,
                      "message": "success",
                      "data": {},
                      "pagination": {
                        "page": 0,
                        "size": 20,
                        "totalElements": 100,
                        "totalPages": 5
                      },
                      "timestamp": "2024-01-01T12:00:00"
                    }
                    ```
                    
                    ## 限流说明
                    
                    - 普通接口：100次/分钟
                    - AI评测接口：10次/分钟
                    - 响应头包含剩余配额：`X-Rate-Limit-Remaining`
                    
                    ## 错误码
                    
                    - 200: 成功
                    - 400: 请求参数错误
                    - 401: 未认证
                    - 403: 无权限
                    - 404: 资源不存在
                    - 429: 请求过于频繁
                    - 500: 服务器错误
                    """)
                .version("1.0.0")
                .contact(new Contact()
                    .name("Learning Platform Team")
                    .email("support@learning-platform.com")
                    .url("https://learning-platform.com"))
                .license(new License()
                    .name("Apache 2.0")
                    .url("https://www.apache.org/licenses/LICENSE-2.0.html"));
    }

    /**
     * JWT安全认证配置
     */
    private SecurityScheme securityScheme() {
        return new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("请输入JWT token，格式：Bearer {token}");
    }
}
