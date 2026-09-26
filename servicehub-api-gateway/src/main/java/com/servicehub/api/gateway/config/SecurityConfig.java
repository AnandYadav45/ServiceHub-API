package com.servicehub.api.gateway.config;

import com.servicehub.api.gateway.filter.GatewayJwtAuthFilter;
import com.servicehub.common.security.jwt.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

public class SecurityConfig {
    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-ms}")
    private Long expirationMs;

    @Bean
    public JwtTokenProvider jwtTokenProvider(String secret , Long expirationMs) {
        return new JwtTokenProvider(secret, expirationMs);
    }

    @Bean
    public GatewayJwtAuthFilter gatewayJwtAuthFilter(JwtTokenProvider jwtTokenProvider){
        return new GatewayJwtAuthFilter(jwtTokenProvider);
    }

}

