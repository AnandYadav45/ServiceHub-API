//package com.servicehub.auth.config;
//
//import com.servicehub.common.security.jwt.JwtTokenProvider;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//@Configuration
//public class JwtAuthConfig {
//
//    @Bean
//    public JwtTokenProvider jwtTokenProvider(
//            @Value("${security.jwt.secret}") String secret,
//            @Value("${security.jwt.expiration}") long expirationTime) {
//
//        return new JwtTokenProvider(secret, expirationTime);
//    }
//}
