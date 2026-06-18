package com.track.adapter.web.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
/**
 * CorsConfig 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Configuration
public class CorsConfig implements WebMvcConfigurer {
    /**
     * addCorsMappings 方法。
     *
     * @param registry 参数。
     * @return 返回结果。
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}

