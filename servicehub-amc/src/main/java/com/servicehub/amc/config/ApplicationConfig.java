package com.servicehub.amc.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class ApplicationConfig {

    @Bean
    public RestClient amcRestClient(RestClient.Builder restClientBuilder,
                                    @Value("${spring.service.amc.base-url}") String amcBaseUrl) {
        return restClientBuilder.baseUrl(amcBaseUrl).build();
    }
}