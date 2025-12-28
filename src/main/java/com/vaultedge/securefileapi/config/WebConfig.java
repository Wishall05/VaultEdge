package com.vaultedge.securefileapi.config;

import com.vaultedge.securefileapi.security.CorrelationIdInterceptor;
import com.vaultedge.securefileapi.security.RapidApiSecretInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web configuration to register interceptors and define global CORS policy.
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final RapidApiSecretInterceptor rapidApiSecretInterceptor;
    private final CorrelationIdInterceptor correlationIdInterceptor;

    @Value("${cors.allowed-origins:https://rapidapi.com}")
    private String[] allowedOrigins;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Add CorrelationIdInterceptor to run for all requests
        registry.addInterceptor(correlationIdInterceptor).order(1);

        // Apply the security interceptor to all API endpoints
        registry.addInterceptor(rapidApiSecretInterceptor)
                .addPathPatterns("/api/**")
                .order(2);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // Apply to all endpoints
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("Authorization", "Content-Type", "X-RapidAPI-User", "X-RapidAPI-Proxy-Secret", "X-Request-ID")
                .maxAge(3600);
    }
}
