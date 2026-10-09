package com.servicehub.api.gateway.exception;

import com.servicehub.common.util.ErrorBodySerializer;
import com.servicehub.common.util.HttpErrorMessages;
import com.servicehub.common.util.ThrowableUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import reactor.netty.http.client.PrematureCloseException;
import tools.jackson.databind.ObjectMapper;
import com.servicehub.api.gateway.filter.CorrelationIdGlobalFilter;
import com.servicehub.common.dto.ApiError;
import com.servicehub.common.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.webflux.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.ConnectException;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Optional;



@Component
@Order(-2)
public class GatewayErrorHandler implements ErrorWebExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GatewayErrorHandler.class);
    private static final String CODE_PREFIX = "GATEWAY";

    private static final List<Class<? extends Throwable>> TIMEOUT_CAUSES = List.of(
            java.util.concurrent.TimeoutException.class,
            io.netty.handler.timeout.TimeoutException.class);
    private static final List<Class<? extends Throwable>> UNAVAILABLE_CAUSES = List.of(
            ConnectException.class,
            UnknownHostException.class);
    private static final List<Class<? extends Throwable>> BAD_GATEWAY_CAUSES = List.of(
            PrematureCloseException.class);

    private final ObjectMapper objectMapper;

    public GatewayErrorHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();

        if (response.isCommitted())
            return Mono.error(ex);

        HttpStatusCode status = resolveStatus(ex);
        Object correlationId = exchange.getAttribute(CorrelationIdGlobalFilter.CORRELATION_ID_ATTRIBUTE);

        logFailure(exchange, status, correlationId, ex);
        ApiResponse<Void> body = ApiResponse.error(new ApiError(
                HttpErrorMessages.errorCode(CODE_PREFIX, status),
                HttpErrorMessages.messageFor(status),
                null));

        Optional<byte[]> serialized = ErrorBodySerializer.serialize(objectMapper::writeValueAsBytes,
                body, correlationId);
        if (serialized.isEmpty()) {
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        byte[] bytes = serialized.orElseGet(() -> ErrorBodySerializer.fallbackBody(CODE_PREFIX));

        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        response.getHeaders().set(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, max-age=0, must-revalidate");
        return response.writeWith(Mono.just(response.bufferFactory().wrap(bytes)));

    }

    private HttpStatusCode resolveStatus(Throwable ex) {
        ResponseStatusException statusException = ThrowableUtils.findCause(ex, ResponseStatusException.class);
        if (statusException != null) {
            return statusException.getStatusCode();
        }
        if (ThrowableUtils.hasAnyCause(ex, TIMEOUT_CAUSES)) {
            return HttpStatus.GATEWAY_TIMEOUT;
        }
        if (ThrowableUtils.hasAnyCause(ex, UNAVAILABLE_CAUSES)) {
            return HttpStatus.SERVICE_UNAVAILABLE;
        }
        if (ThrowableUtils.hasAnyCause(ex, BAD_GATEWAY_CAUSES)) {
            return HttpStatus.BAD_GATEWAY;
        }
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

    private void logFailure(ServerWebExchange exchange, HttpStatusCode status,
                            Object correlationId, Throwable ex) {
        String path = exchange.getRequest().getPath().value();
        if (status.value() == 500) {
            log.error("Gateway request failed. correlationId={} path={} status={}",
                    correlationId, path, status.value(), ex);
        } else if (status.is5xxServerError()) {
            log.warn("Upstream problem. correlationId={} path={} status={} cause={}",
                    correlationId, path, status.value(), ex.toString());
        } else {
            log.debug("Gateway rejected request. correlationId={} path={} status={}",
                    correlationId, path, status.value());
        }
    }
}
