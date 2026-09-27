package com.servicehub.api.gateway.filter;

import com.servicehub.api.gateway.helper.GatewayFilterOrder;
import com.servicehub.common.security.jwt.JwtTokenProvider;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
public class GatewayJwtAuthFilter implements WebFilter, Ordered {

    private final JwtTokenProvider jwtTokenProvider;

    public GatewayJwtAuthFilter(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    private static final String[] PUBLIC_PATH_PREFIXES = {
            "/api/v1/auth/register", "/api/v1/auth/login", "/api/v1/auth/otp",
            "/api/v1/auth/forgot-password", "/api/v1/auth/reset-password",
            "/api/v1/auth/refresh", "/api/v1/auth/logout",
            "/uploads/", "/actuator/health", "/api/v1/auth/test"
    };



    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        // Public Path skipped
        String path = exchange.getRequest().getURI().getPath();
        for(String prefix : PUBLIC_PATH_PREFIXES){
            if(path.startsWith(prefix)){
                return chain.filter(exchange);
            }
        }
        String header = exchange.getRequest().getHeaders().getFirst("Authorization");
        if(header == null || !header.startsWith("Bearer ")){
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
        try {
            jwtTokenProvider.parseClaims(header.substring(7));
        } catch (Exception e) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
        return chain.filter(exchange);
    }

    @Override
    public int getOrder() {
        return GatewayFilterOrder.JWT_AUTH;
    }
}
