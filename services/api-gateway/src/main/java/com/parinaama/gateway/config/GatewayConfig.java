package com.parinaama.gateway.config;

import com.parinaama.gateway.filter.JwtAuthenticationFilter;
import com.parinaama.common.util.JwtUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;

/**
 * Gateway configuration for CORS, filters, and security settings
 */
@Configuration
public class GatewayConfig {

    // CORS is now handled by custom CorsWebFilter component

    /**
     * Register JWT authentication filter
     */
    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtUtil jwtUtil) {
        return new JwtAuthenticationFilter(jwtUtil);
    }
}