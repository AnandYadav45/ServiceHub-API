//package com.servicehub.api.gateway.config;
//
//import com.github.benmanes.caffeine.cache.Cache;
//import com.github.benmanes.caffeine.cache.Caffeine;
//import com.servicehub.api.gateway.helper.GatewayFilterOrder;
//import org.springframework.cloud.gateway.filter.GatewayFilterChain;
//import org.springframework.cloud.gateway.filter.GlobalFilter;
//import org.springframework.cloud.gateway.support.ipresolver.XForwardedRemoteAddressResolver;
//import org.springframework.core.Ordered;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.HttpMethod;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.server.reactive.ServerHttpRequest;
//import org.springframework.stereotype.Component;
//import org.springframework.web.server.ServerWebExchange;
//import reactor.core.publisher.Mono;
//
//
//import java.time.Duration;
//import java.util.Objects;
//import java.util.concurrent.TimeUnit;
//import java.util.concurrent.atomic.AtomicInteger;
//
//@Component
//public class RateLimitGlobalFilter implements GlobalFilter, Ordered {
//    private record Policy(String name, int perMinute) {
//    }
//
//    private static final Policy AUTH = new Policy("auth", 5);      // login / otp
//    private static final Policy WRITES = new Policy("writes", 30);   // POST/PUT/PATCH/DELETE
//    private static final Policy READS = new Policy("reads", 120);
//
//    private final Cache<String, Bucket> buckets = Caffeine.newBuilder()
//            .expireAfterAccess(Duration.ofMinutes(10))
//            .maximumSize(100_000)
//            .build();
//
//    @Override
//    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
//        var req = exchange.getRequest();
//        Policy policy = pick(req);
//        String key = policy.name() + ":" + clientIp(exchange);
//
//        Bucket bucket = buckets.get(key, k -> Bucket.builder()
//                .addLimit(l -> l.capacity(policy.perMinute()).refillGreedy(policy.perMinute(), Duration.ofMinutes(1)))
//                .build());
//
//        ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
//        if (probe.isConsumed()) {
//            exchange.getResponse().getHeaders().set("X-RateLimit-Remaining", String.valueOf(probe.getRemainingTokens()));
//            return chain.filter(exchange);
//        }
//        long retryAfter = Math.max(1, TimeUnit.NANOSECONDS.toSeconds(probe.getNanosToWaitForRefill()));
//        var res = exchange.getResponse();
//        res.setStatusCode(HttpStatus.TOO_MANY_REQUESTS);
//        res.getHeaders().set(HttpHeaders.RETRY_AFTER, String.valueOf(retryAfter));
//        return res.setComplete();   // or write your standard JSON error body here
//    }
//
//    private Policy pick(ServerHttpRequest req) {
//        String path = req.getPath().value();
//        if (path.startsWith("/api/v1/auth/login") || path.startsWith("/api/v1/auth/otp")) return AUTH;
//        return HttpMethod.GET.equals(req.getMethod()) ? READS : WRITES;
//    }
//
//    private String clientIp(ServerWebExchange ex) {
//        // behind nginx/ALB trust exactly one proxy hop, never the raw X-Forwarded-For, which a client can spoof
//        var addr = XForwardedRemoteAddressResolver.maxTrustedIndex(1).resolve(ex);
//        return addr.getAddress().getHostAddress();
//    }
//
//    @Override
//    public int getOrder() {
//        return Ordered.HIGHEST_PRECEDENCE + 1;
//    }   // right after correlation
//}