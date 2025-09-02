package com.parinaama.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.parinaama.common.util.JwtUtil;
import com.parinaama.gateway.dto.UserContext;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * JWT Authentication Filter for API Gateway
 * 
 * This filter:
 * 1. Validates JWT tokens for secured endpoints
 * 2. Extracts user context from tokens
 * 3. Forwards user context to downstream services via headers
 * 4. Handles authentication errors gracefully
 */
@Slf4j
@Component
public class JwtAuthenticationFilter extends AbstractGatewayFilterFactory<JwtAuthenticationFilter.Config> {

    private JwtUtil jwtUtil;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Public endpoints that don't require authentication
    private static final List<String> PUBLIC_ENDPOINTS = Arrays.asList(
        "/api/v1/auth/login",
        "/api/v1/auth/register", 
        "/api/v1/auth/refresh",
        "/api/v1/auth/create-admin",
        "/api/v1/auth/fix-admin-roles",
        "/actuator/health",
        "/actuator/info"
    );

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        super(Config.class);
        this.jwtUtil = jwtUtil;
    }

    @Override
    public GatewayFilter apply(Config config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            String path = request.getURI().getPath();
            String method = request.getMethod().name();
            
            log.debug("Processing request: {} {}", method, path);
            
            // Skip authentication for OPTIONS requests (CORS preflight)
            if ("OPTIONS".equals(method)) {
                log.debug("Skipping authentication for OPTIONS request: {}", path);
                return chain.filter(exchange);
            }
            
            // Skip authentication for public endpoints
            if (isPublicEndpoint(path)) {
                log.debug("Skipping authentication for public endpoint: {}", path);
                return chain.filter(exchange);
            }
            
            // Extract JWT token from Authorization header
            String token = extractToken(request);
            if (token == null) {
                log.warn("Missing Authorization header for secured endpoint: {}", path);
                return handleUnauthorized(exchange, "Missing Authorization header");
            }
            
            try {
                // Validate token and extract user context
                if (!jwtUtil.validateToken(token)) {
                    log.warn("Invalid JWT token for request: {}", path);
                    return handleUnauthorized(exchange, "Invalid token");
                }
                
                // Extract user context from token
                UserContext userContext = extractUserContext(token, request);
                
                // Forward user context to downstream services
                ServerHttpRequest modifiedRequest = addUserContextHeaders(request, userContext);
                ServerWebExchange modifiedExchange = exchange.mutate()
                    .request(modifiedRequest)
                    .build();
                
                log.debug("Successfully authenticated user: {} for path: {}", 
                    userContext.getUsername(), path);
                log.debug("Forwarding request to downstream service with headers: X-User-Id={}, X-Username={}", 
                    userContext.getUserId(), userContext.getUsername());
                
                return chain.filter(modifiedExchange);
                
            } catch (Exception e) {
                log.error("Authentication error for path: {}", path, e);
                log.error("Exception details: ", e);
                return handleUnauthorized(exchange, "Authentication failed: " + e.getMessage());
            }
        };
    }

    /**
     * Check if the endpoint is public (doesn't require authentication)
     */
    private boolean isPublicEndpoint(String path) {
        return PUBLIC_ENDPOINTS.stream().anyMatch(path::startsWith);
    }

    /**
     * Extract JWT token from Authorization header
     */
    private String extractToken(ServerHttpRequest request) {
        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }

    /**
     * Extract user context from JWT token
     */
    private UserContext extractUserContext(String token, ServerHttpRequest request) {
        Claims claims = jwtUtil.getClaimsFromToken(token);
        
        // Generate unique request ID for tracing
        String requestId = UUID.randomUUID().toString();
        
        // Determine client type from User-Agent or custom header
        String clientType = determineClientType(request);
        
        return UserContext.builder()
            .userId(UUID.fromString(claims.getSubject()))
            .username(claims.get("username", String.class))
            .email(claims.get("email", String.class))
            .roles(claims.get("roles", List.class))
            .tenantId(claims.get("tenantId", String.class))
            .sessionId(claims.get("sessionId", String.class))
            .tokenExpiry(claims.getExpiration().getTime())
            .enterpriseId(claims.get("enterpriseId") != null ? 
                UUID.fromString(claims.get("enterpriseId", String.class)) : null)
            .enterpriseName(claims.get("enterpriseName", String.class))
            .requestId(requestId)
            .clientType(clientType)
            .build();
    }

    /**
     * Determine client type from request headers
     */
    private String determineClientType(ServerHttpRequest request) {
        String userAgent = request.getHeaders().getFirst("User-Agent");
        String clientType = request.getHeaders().getFirst("X-Client-Type");
        
        if (clientType != null) {
            return clientType;
        }
        
        if (userAgent != null) {
            if (userAgent.contains("AdminUI")) return "ADMIN_UI";
            if (userAgent.contains("ConnectUI")) return "CONNECT_UI";
        }
        
        return "API";
    }

    /**
     * Add user context as headers for downstream services
     */
    private ServerHttpRequest addUserContextHeaders(ServerHttpRequest request, UserContext userContext) {
        try {
            return request.mutate()
                .header("X-User-Id", userContext.getUserId().toString())
                .header("X-Username", userContext.getUsername())
                .header("X-User-Email", userContext.getEmail() != null ? userContext.getEmail() : "")
                .header("X-User-Roles", userContext.getRoles() != null ? 
                    String.join(",", userContext.getRoles()) : "")
                .header("X-Tenant-Id", userContext.getTenantId() != null ? userContext.getTenantId() : "")
                .header("X-Session-Id", userContext.getSessionId() != null ? userContext.getSessionId() : "")
                .header("X-Enterprise-Id", userContext.getEnterpriseId() != null ? 
                    userContext.getEnterpriseId().toString() : "")
                .header("X-Enterprise-Name", userContext.getEnterpriseName() != null ? 
                    userContext.getEnterpriseName() : "")
                .header("X-Request-Id", userContext.getRequestId())
                .header("X-Client-Type", userContext.getClientType())
                .header("X-User-Context", objectMapper.writeValueAsString(userContext))
                .build();
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize user context", e);
            // Fallback to basic headers
            return request.mutate()
                .header("X-User-Id", userContext.getUserId().toString())
                .header("X-Username", userContext.getUsername())
                .header("X-Request-Id", userContext.getRequestId())
                .build();
        }
    }

    /**
     * Handle unauthorized requests
     */
    private Mono<Void> handleUnauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        
        String body = String.format("{\"error\":\"Unauthorized\",\"message\":\"%s\"}", message);
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes());
        
        return response.writeWith(Mono.just(buffer));
    }

    /**
     * Configuration class for the filter
     */
    public static class Config {
        // Configuration properties can be added here if needed
    }
}