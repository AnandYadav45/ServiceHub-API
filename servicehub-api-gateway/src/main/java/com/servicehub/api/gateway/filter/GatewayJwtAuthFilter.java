package com.servicehub.api.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.servicehub.api.gateway.helper.GatewayFilterOrder;
import com.servicehub.common.dto.ApiError;
import com.servicehub.common.dto.ApiResponse;
import com.servicehub.common.security.jwt.JwtTokenProvider;
import io.jsonwebtoken.JwtException;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.Set;

@Component
public class GatewayJwtAuthFilter implements WebFilter, Ordered {

    private final JwtTokenProvider jwtTokenProvider;
    private final ObjectMapper objectMapper;

    public GatewayJwtAuthFilter(JwtTokenProvider jwtTokenProvider, ObjectMapper objectMapper) {

        this.jwtTokenProvider = jwtTokenProvider;
        this.objectMapper = objectMapper;
    }

    private static final Set<String> PUBLIC_PATH_PREFIXES =
            Set.of(
                    "/api/v1/auth/register",
                    "/api/v1/auth/login",
                    "/api/v1/auth/forgot-password",
                    "/api/v1/auth/reset-password",
                    "/api/v1/auth/refresh"
            );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {

        if (isPublicRequest(exchange)) {
            return chain.filter(exchange);
        }
        String authorization = exchange.getRequest()
                .getHeaders()
                .getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.regionMatches(
                true, 0, "Bearer ", 0, 7)) {
            return unauthorized(exchange);
        }
        String token = authorization.substring(7).trim();
        if (token.isEmpty()) {
            return unauthorized(exchange);
        }
        try {
            jwtTokenProvider.parseClaims(token);
        } catch (JwtException | IllegalArgumentException ex) {
            return unauthorized(exchange);
        }

        return chain.filter(exchange);
    }

    private boolean isPublicRequest(
            ServerWebExchange exchange) {

        HttpMethod method = exchange.getRequest().getMethod();

        String path = exchange.getRequest()
                .getPath()
                .value();

        // Allow browser CORS preflight requests.
        if (HttpMethod.OPTIONS.equals(method)) {
            return true;
        }

        // Authentication endpoints are public only for POST.
        if (HttpMethod.POST.equals(method)
                && PUBLIC_PATH_PREFIXES.contains(path)) {
            return true;
        }

        // OTP send/verification endpoints.
        if (HttpMethod.POST.equals(method)
                && (path.equals("/api/v1/auth/otp")
                || path.startsWith("/api/v1/auth/otp/"))) {
            return true;
        }

        // Product/static files may be public for GET only.
        // Keep uploads themselves protected.
        return HttpMethod.GET.equals(method)
                && (path.equals("/uploads")
                || path.startsWith("/uploads/"));
    }

    private Mono<Void> unauthorized(
            ServerWebExchange exchange) {
        var response = exchange.getResponse();
        if (response.isCommitted()) {
            return Mono.empty();
        }
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        response.getHeaders().set(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        response.getHeaders().set( HttpHeaders.CACHE_CONTROL, "no-store");
        ApiResponse<Void> body = ApiResponse.error(
                new ApiError("SECURITY-401-003","Authentication required",
                        null
                )
        );
        final byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(body);
        } catch (Exception ex) {
            return Mono.error(ex);
        }
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }



//    @Override
//    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
//        // Public Path skipped
//        String path = exchange.getRequest().getURI().getPath();
//        for(String prefix : PUBLIC_PATH_PREFIXES){
//            if(path.startsWith(prefix)){
//                return chain.filter(exchange);
//            }
//        }
//        String header = exchange.getRequest().getHeaders().getFirst("Authorization");
//        if(header == null || !header.startsWith("Bearer ")){
//            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
//            return exchange.getResponse().setComplete();
//        }
//        try {
//            jwtTokenProvider.parseClaims(header.substring(7));
//        } catch (Exception e) {
//            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
//            return exchange.getResponse().setComplete();
//        }
//        return chain.filter(exchange);
//    }

    @Override
    public int getOrder() {
        return GatewayFilterOrder.JWT_AUTH;
    }

}
