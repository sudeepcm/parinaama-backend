package com.parinaama.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/**
 * API Gateway Application for Parinaama Microservices
 * 
 * Features:
 * - JWT token validation for all secured endpoints
 * - User context extraction and forwarding
 * - Route management for all microservices
 * - CORS support for frontend applications
 * - Rate limiting and security policies
 * - Centralized logging and monitoring
 */
@SpringBootApplication(exclude = {
    org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration.class,
    org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration.class
})
@ComponentScan(basePackages = {
    "com.parinaama.gateway",
    "com.parinaama.common.util"  // Only include utilities, not database config
})
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    // Routes are configured in application.yml for better maintainability
    // This allows for easier configuration management across environments
    // and proper integration with Spring Cloud Gateway filters
}