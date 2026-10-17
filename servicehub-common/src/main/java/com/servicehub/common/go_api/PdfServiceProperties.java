package com.servicehub.common.go_api;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.go-service")
public record PdfServiceProperties(
        String baseUrl,
        String createPdfPath,
        Duration connectTimeout,
        Duration readTimeout
) {
    public PdfServiceProperties {
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("app.pdf-service.base-url must not be blank");
        }

        if (createPdfPath == null || createPdfPath.isBlank()) {
            createPdfPath = "/servicehub-app/createPdf";
        }

        if (connectTimeout == null) {
            connectTimeout = Duration.ofSeconds(2);
        }

        if (readTimeout == null) {
            readTimeout = Duration.ofSeconds(30);
        }

    }
}
