package com.servicehub.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "app.rest-client")
public record RestClientProperties(
        Duration connectTimeout,
        Duration readTimeout,
        Duration poolAcquireTimeout,
        Integer maxConnections,
        Integer maxConnectionsPerRoute,
        Duration connectionTtl,
        Duration validateAfterInactivity) {

    public RestClientProperties {
        connectTimeout = connectTimeout != null ? connectTimeout : Duration.ofSeconds(1);
        readTimeout = readTimeout != null ? readTimeout : Duration.ofSeconds(3);
        poolAcquireTimeout = poolAcquireTimeout != null ? poolAcquireTimeout : Duration.ofSeconds(1);
        maxConnections = maxConnections != null ? maxConnections : 100;
        maxConnectionsPerRoute = maxConnectionsPerRoute != null ? maxConnectionsPerRoute : 20;
        connectionTtl = connectionTtl != null ? connectionTtl : Duration.ofMinutes(5);
        validateAfterInactivity = validateAfterInactivity != null ? validateAfterInactivity : Duration.ofSeconds(2);
    }
}