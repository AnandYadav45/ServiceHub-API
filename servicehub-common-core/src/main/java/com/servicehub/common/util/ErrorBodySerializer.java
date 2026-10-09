package com.servicehub.common.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

public final class ErrorBodySerializer {

    private static final Logger log = LoggerFactory.getLogger(ErrorBodySerializer.class);

    private ErrorBodySerializer() {}

    /** Works with any JSON library, for example objectMapper::writeValueAsBytes. */
    @FunctionalInterface
    public interface Writer {
        byte[] write(Object value) throws Exception;
    }

    public static Optional<byte[]> serialize(Writer writer, Object body, Object correlationId) {
        try {
            return Optional.of(writer.write(body));
        } catch (Exception e) {
            log.error("Failed to serialize error response. correlationId={}", correlationId, e);
            return Optional.empty();
        }
    }

    /** Hand-built JSON used only when normal serialization fails. */
    public static byte[] fallbackBody(String codePrefix) {
        return ("{\"success\":false,\"data\":null,"
                + "\"error\":{\"code\":\"" + codePrefix + "-500-000\","
                + "\"message\":\"Unable to process request\",\"details\":null},"
                + "\"timestamp\":null}").getBytes(StandardCharsets.UTF_8);
    }
}