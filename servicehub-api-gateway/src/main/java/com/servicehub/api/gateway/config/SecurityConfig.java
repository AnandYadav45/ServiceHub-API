package com.servicehub.api.gateway.config;

import com.servicehub.api.gateway.filter.GatewayJwtAuthFilter;
import com.servicehub.common.security.jwt.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SecurityConfig {

    @Bean
    public JwtTokenProvider jwtTokenProvider(
            @Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.expiration}") long expirationMs) {

        return new JwtTokenProvider(secret, expirationMs);
    }

    @Bean
    public GatewayJwtAuthFilter gatewayJwtAuthFilter(
            JwtTokenProvider jwtTokenProvider) {

        return new GatewayJwtAuthFilter(jwtTokenProvider);
    }
//    @Value("${security.jwt.secret}")
//    private String secret;
//
//    @Value("${security.jwt.expiration}")
//    private Long expirationMs;
//
//    @Bean
//    public JwtTokenProvider jwtTokenProvider(String secret , Long expirationMs) {
//        return new JwtTokenProvider(secret, expirationMs);
//    }
//
//    @Bean
//    public GatewayJwtAuthFilter gatewayJwtAuthFilter(JwtTokenProvider jwtTokenProvider){
//        return new GatewayJwtAuthFilter(jwtTokenProvider);
//    }

}

