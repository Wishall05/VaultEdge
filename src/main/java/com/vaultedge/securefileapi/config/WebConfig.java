package com.vaultedge.securefileapi.config;

import com.vaultedge.securefileapi.security.CorrelationIdInterceptor;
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
    private final CorrelationIdInterceptor correlationIdInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Add CorrelationIdInterceptor to run for all requests
        registry.addInterceptor(correlationIdInterceptor).order(1);

        // Apply the security interceptor to all API endpoints
        registry.addInterceptor(rapidApiSecretInterceptor)
                .addPathPatterns("/api/**")
                .order(2);
    }
}
