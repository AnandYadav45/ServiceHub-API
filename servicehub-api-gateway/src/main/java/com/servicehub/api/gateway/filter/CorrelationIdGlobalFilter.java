package com.servicehub.api.gateway.filter;

import com.servicehub.api.gateway.helper.GatewayFilterOrder;
import com.servicehub.common.util.RegexPatternsUtil;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.UUID;


@Component
public class CorrelationIdGlobalFilter implements WebFilter, Ordered {

   // public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";

    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    public static final String CORRELATION_ID_ATTRIBUTE =
            CorrelationIdGlobalFilter.class.getName() + ".correlationId";
//    private static final Pattern VALID_CORRELATION_ID = Pattern.compile("^[A-Za-z0-9._-]{1,64}$");


    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String incomingId = exchange.getRequest().getHeaders()
                .getFirst(CORRELATION_ID_HEADER);
        String correlationId =
                incomingId != null && RegexPatternsUtil.VALID_CORRELATION_ID
                        .matcher(incomingId)
                        .matches()
                        ? incomingId
                        : UUID.randomUUID().toString();
        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                .headers(header ->header
                        .set(CORRELATION_ID_HEADER,correlationId))
                .build();
        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(mutatedRequest)
                .build();

        mutatedExchange.getAttributes().put(CORRELATION_ID_ATTRIBUTE, correlationId);
        mutatedExchange.getResponse().getHeaders().set(CORRELATION_ID_HEADER, correlationId);
        return chain.filter(mutatedExchange);

    }

    @Override
    public int getOrder() {
        return GatewayFilterOrder.CORRELATION_ID;
    }
}
