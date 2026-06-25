package com.assf.competition.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.List;

@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // 前端地址
        config.setAllowedOrigins(List.of("http://localhost:3000"));

        // 允许的方法（含预检OPTIONS）
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));

        // 允许的请求头（Authorization 必须允许）
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));

        // 允许暴露的响应头（如果你有下载文件等）
        config.setExposedHeaders(List.of("Content-Disposition"));

        // 是否允许携带 cookie（JWT 一般不需要；如果不用 cookie，设 false 也行）
        config.setAllowCredentials(true);

        // 预检缓存时间
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 对所有路径生效
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
