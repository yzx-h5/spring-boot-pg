package com.example.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.List;

/**
 * 跨域配置类
 * 用于处理前后端分离项目的跨域请求问题
 * 支持从配置文件读取跨域配置，便于不同环境使用不同的跨域策略
 */
@Configuration
public class CorsConfig {

    @Value("${app.cors.allowed-origins:*}")
    private String allowedOrigins;

    @Value("${app.cors.allow-credentials:true}")
    private Boolean allowCredentials;

    @Value("${app.cors.max-age:3600}")
    private Long maxAge;

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();
        
        // 设置允许的源地址
        // 如果配置为 "*"，则使用 addAllowedOriginPattern
        // 如果配置为具体域名，则使用 addAllowedOrigin
        if ("*".equals(allowedOrigins)) {
            config.addAllowedOriginPattern("*");
        } else {
            // 支持配置多个域名，用逗号分隔
            List<String> origins = Arrays.asList(allowedOrigins.split(","));
            origins.forEach(origin -> config.addAllowedOrigin(origin.trim()));
        }
        
        // 允许携带凭证（如 Cookie、Authorization header）
        config.setAllowCredentials(allowCredentials);
        
        // 允许所有请求头
        config.addAllowedHeader("*");
        
        // 允许的 HTTP 方法
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        
        // 预检请求的有效期（秒），减少 OPTIONS 请求次数
        config.setMaxAge(maxAge);
        
        // 允许浏览器访问的响应头
        config.addExposedHeader("Authorization");
        config.addExposedHeader("Content-Type");
        config.addExposedHeader("X-Requested-With");
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 对所有路径应用此配置
        source.registerCorsConfiguration("/**", config);
        
        return new CorsFilter(source);
    }
}

