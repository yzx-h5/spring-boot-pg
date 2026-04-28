package com.example.config;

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

import java.util.Arrays;

/**
 * OpenAPI/Swagger 配置类
 * 用于生成 API 文档
 */
@Configuration
public class OpenApiConfig {

    @Value("${spring.application.name:Spring Boot Application}")
    private String applicationName;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                // 服务器配置
                .servers(Arrays.asList(
                        new Server().url("http://localhost:8080").description("本地开发环境"),
                        new Server().url("https://your-api-domain.com").description("生产环境")
                ))
                // API 基本信息
                .info(new Info()
                        .title(applicationName + " API 文档")
                        .version("1.0.0")
                        .description("RESTful API 文档 - 包含用户认证、PDF处理、Redis缓存等功能")
                        .contact(new Contact()
                                .name("开发团队")
                                .email("dev@example.com")
                                .url("https://example.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                // 安全认证配置（JWT）
                .components(new Components()
                        .addSecuritySchemes("bearer-jwt", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("请在下方输入 JWT token（不需要添加 'Bearer ' 前缀）")))
                // 全局应用 JWT 认证
                .addSecurityItem(new SecurityRequirement().addList("bearer-jwt"));
    }
}

