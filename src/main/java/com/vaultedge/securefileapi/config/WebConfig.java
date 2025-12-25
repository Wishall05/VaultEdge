package com.vaultedge.securefileapi.config;

import com.vaultedge.securefileapi.security.RapidApiSecretInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web configuration to register interceptors.
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final RapidApiSecretInterceptor rapidApiSecretInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Apply the security interceptor to all API endpoints
        registry.addInterceptor(rapidApiSecretInterceptor)
                .addPathPatterns("/api/**");
    }
}
