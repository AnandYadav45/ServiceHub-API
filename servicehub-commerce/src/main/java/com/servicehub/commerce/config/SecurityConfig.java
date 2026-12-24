package com.servicehub.commerce.config;

import com.servicehub.common.config.SecurityHeaderCustomizer;
import com.servicehub.common.filter.JwtAuthenticationFilter;
import com.servicehub.common.security.jwt.RestAccessDeniedHandler;
import com.servicehub.common.security.jwt.RestAuthenticationEntryPoint;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain chain(HttpSecurity http, JwtAuthenticationFilter jwt,
                              RestAuthenticationEntryPoint entryPoint,
                              RestAccessDeniedHandler deniedHandler) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(a -> a
                        .requestMatchers("/actuator/health")
                        .permitAll()

                        .requestMatchers("/actuator/prometheus").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/v1/public/**", "/uploads/**")
                        .permitAll()
                        .requestMatchers("/api/v1/admin/products/**")
                        .hasRole("ADMIN")

                        .requestMatchers("/api/v1/orders/**")
                        .hasAnyRole("CUSTOMER", "ADMIN")
                        .anyRequest().authenticated())

                .sessionManagement(s ->
                        s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e ->
                        e.authenticationEntryPoint(entryPoint)
                                .accessDeniedHandler(deniedHandler))
                .addFilterBefore(jwt, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}