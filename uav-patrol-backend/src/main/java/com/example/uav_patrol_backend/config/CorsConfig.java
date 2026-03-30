package com.example.uav_patrol_backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration // 告诉 Spring Boot，这是一个配置类，启动时请加载它
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // 允许所有接口被跨域访问（包括 /uav 和 /user）
                .allowedOriginPatterns("*") // 允许所有的前端域名访问（比如 localhost:5173）
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // 允许的请求方式
                .allowedHeaders("*") // 允许所有的请求头
                .allowCredentials(true) // 允许前端携带验证信息（比如 Cookie/Token）
                .maxAge(3600); // 这个通行证的有效期是 3600 秒
    }
}