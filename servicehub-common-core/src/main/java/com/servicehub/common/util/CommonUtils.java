package com.servicehub.common.util;

import org.springframework.web.server.ServerWebExchange;

public final class CommonUtils {
    private static final String X_FORWARDED_FOR = "X-Forwarded-For";
    private static final String X_REAL_IP = "X-Real-IP";

    private CommonUtils() {
    }

    public static String getClientIp(ServerWebExchange exchange) {

        // Production: reverse proxy / load balancer
        String forwardedFor = exchange.getRequest().getHeaders().getFirst(X_FORWARDED_FOR);

        if (forwardedFor != null && !forwardedFor.isBlank()) {
            // X-Forwarded-For: client, proxy1, proxy2
            return forwardedFor.split(",")[0].trim();
        }
        // Common with Nginx
        String realIp = exchange.getRequest().getHeaders().getFirst(X_REAL_IP);

        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        // Local/direct request
        if (exchange.getRequest().getRemoteAddress() != null
                && exchange.getRequest().getRemoteAddress().getAddress() != null) {
            return exchange.getRequest()
                    .getRemoteAddress()
                    .getAddress()
                    .getHostAddress();
        }

        return "unknown";
    }
}
