package com.servicehub.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.rest-client")
public record RestClientProperties(
        Duration connectTimeout,
        Duration readTimeout
) {

    public RestClientProperties {
        connectTimeout = connectTimeout != null
                ? connectTimeout
                : Duration.ofSeconds(2);

        readTimeout = readTimeout != null
                ? readTimeout
                : Duration.ofSeconds(5);
    }
}