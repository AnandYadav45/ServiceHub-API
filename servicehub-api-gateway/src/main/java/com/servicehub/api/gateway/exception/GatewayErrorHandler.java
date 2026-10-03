package com.servicehub.api.gateway.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.servicehub.api.gateway.filter.CorrelationIdGlobalFilter;
import com.servicehub.common.dto.ApiError;
import com.servicehub.common.dto.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.webflux.error.ErrorWebExceptionHandler;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.ConnectException;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;


@Component
@Order(-2)
public class GatewayErrorHandler implements ErrorWebExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GatewayErrorHandler.class);

    private final ObjectMapper objectMapper;

    public GatewayErrorHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        ServerHttpResponse response = exchange.getResponse();

        if (response.isCommitted())
            return Mono.error(ex);

        HttpStatus status = resolveStatus(ex);
        Object correlationId = exchange.getAttribute(
                CorrelationIdGlobalFilter.CORRELATION_ID_ATTRIBUTE);
        log.error("Gateway request failed. correlationId={} path={} "
                        + "status={} exceptionType={}",
                correlationId,
                exchange.getRequest().getPath().value(),
                status.value(),
                ex.getClass().getSimpleName(),
                ex
        );

        response.setStatusCode(status);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        response.getHeaders().set("Cache-Control", "no-store");

        ApiResponse<Void> body = ApiResponse.error(
                new ApiError(
                        "Gateway-" + status.value() + "-001",
                        "Unable to process request",
                        null
                )
        );
        if (status.is5xxServerError()) {
            log.error("Gateway request failed. correlationId={} path={} status={} exceptionType={}",
                    correlationId, exchange.getRequest().getPath().value(), status.value(),
                    ex.getClass().getSimpleName(), ex);
        } else {
            log.warn("Gateway rejected request. correlationId={} path={} status={}",
                    correlationId, exchange.getRequest().getPath().value(), status.value());
        }

        final byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(body);
        } catch (Exception serializationException) {
            log.error("Failed to serialize Gateway error response. " + "correlationId={}",
                    correlationId,
                    serializationException
            );
            response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
            response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
            byte[] fallback =
                    "{\"success\":false,\"data\":null,"
                            .concat("\"error\":{\"code\":\"GATEWAY-500-001\",")
                            .concat("\"message\":\"Unable to process request\",")
                            .concat("\"details\":null},")
                            .concat("\"timestamp\":null}")
                            .getBytes(StandardCharsets.UTF_8);

            DataBuffer buffer = response.bufferFactory().wrap(fallback);
            return response.writeWith(Mono.just(buffer));

        }
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));

    }

    private HttpStatus resolveStatus(Throwable exception) {
        if (hasCause(exception, ResponseStatusException.class)) {
            ResponseStatusException statusException =
                    findCause(exception, ResponseStatusException.class);
            int value = statusException.getStatusCode().value();
            HttpStatus resolved = HttpStatus.resolve(value);
            return resolved != null
                    ? resolved
                    : HttpStatus.INTERNAL_SERVER_ERROR;
        }

        if (hasCause(exception, TimeoutException.class)) {
            return HttpStatus.GATEWAY_TIMEOUT;
        }

        if (hasCause(exception, ConnectException.class)
                || hasCause(exception, UnknownHostException.class)) {
            return HttpStatus.SERVICE_UNAVAILABLE;
        }

        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
    private boolean hasCause(
            Throwable exception,
            Class<? extends Throwable> type) {
        return findCause(exception, type) != null;
    }
    private <T extends Throwable> T findCause(
            Throwable exception,
            Class<T> type) {
        Throwable current = exception;
        while (current != null) {
            if (type.isInstance(current)) {
                return type.cast(current);
            }
            Throwable next = current.getCause();
            if (next == current) {
                break;
            }
            current = next;
        }
        return null;
    }
}
