package com.servicehub.api.gateway.filter;

import com.servicehub.api.gateway.helper.GatewayFilterOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
public class GatewayRequestLoggingFilter implements WebFilter, Ordered {

    private static final Logger log = LoggerFactory.getLogger("com.servicehub.access");

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        if (path.startsWith("/actuator/")) {
            return chain.filter(exchange);
        }

        long start = System.nanoTime();
        return chain.filter(exchange)
                .doFinally(signalType -> {
            long durationMs = (System.nanoTime() - start)/1000000;
            Object correlationId = exchange.getAttribute(CorrelationIdGlobalFilter.CORRELATION_ID_ATTRIBUTE);
            HttpStatusCode status = exchange.getResponse().getStatusCode();
            String statusValue = status == null
                    ? "UNKNOWN"
                    : String.valueOf(status.value());
                    log.info("correlationId={} method={} path={} " + "status={} durationMs={}ms signal={}",
                            correlationId,
                            exchange.getRequest().getMethod(),
                            path,
                            statusValue,
                            durationMs,
                            signalType
            );
        });
    }

    @Override
    public int getOrder() {
        return GatewayFilterOrder.REQUEST_LOGGING;
    }
}
