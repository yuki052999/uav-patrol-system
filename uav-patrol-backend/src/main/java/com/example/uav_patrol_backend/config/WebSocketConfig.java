package com.example.uav_patrol_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.ServerEndpointExporter;

@Configuration // 告诉 Spring 这是一个配置类
public class WebSocketConfig {
    
    @Bean
    public ServerEndpointExporter serverEndpointExporter() {
        // 这个 Bean 的作用是自动扫描并开启 WebSocket 服务
        return new ServerEndpointExporter();
    }
}