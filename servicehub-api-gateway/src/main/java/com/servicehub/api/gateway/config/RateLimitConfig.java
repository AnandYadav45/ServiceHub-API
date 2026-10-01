//package com.servicehub.api.gateway.config;
//
//import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
//import org.springframework.cloud.gateway.support.ipresolver.XForwardedRemoteAddressResolver;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import reactor.core.publisher.Mono;
//
//import java.net.InetAddress;
//import java.net.InetSocketAddress;
//
//@Configuration
//public class RateLimitConfig {
//
//    @Bean
//    public KeyResolver clientIpKeyResolver() {
//        XForwardedRemoteAddressResolver resolver = XForwardedRemoteAddressResolver.maxTrustedIndex(1);
//        return exchange -> Mono.fromSupplier(() -> {
//            InetSocketAddress address = resolver.resolve(exchange);
//            if (address == null) {
//                return "unknown";
//            }
//            InetAddress inetAddress = address.getAddress();
//            return inetAddress != null
//                    ? inetAddress.getHostAddress()
//                    : address.getHostString();
//        });
//    }
//}