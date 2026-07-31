package com.track.adapter.web.config;

import com.track.adapter.web.filter.AuthInterceptor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
/**
 * WebMvcConfig 类。
 *
 * @author TinaXiao
 * @since 2026-05-12
 * @version 1.0
 */

@Component
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    /**
     * WebMvcConfig 方法。
     *
     * @param authInterceptor 参数。
     */

    public WebMvcConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }
    /**
     * addInterceptors 方法。
     *
     * @param registry 参数。
     * @return 返回结果。
     */

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/track-data/report",
                        "/api/track-data/batch-report",
                        "/api/event-manage/all",
                        "/api/track-config/all",
                        "/api/api-interface/referenced-paths"
                );
    }
}

