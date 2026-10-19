package com.servicehub.api.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutesConfig {

    @Bean
    public RouteLocator routeLocator(
            RouteLocatorBuilder builder,
            @Value("${AUTH_SERVICE_URL:http://localhost:8081}") String authServiceUrl,
            @Value("${CRM_SERVICE_URL:http://localhost:8082}") String crmServiceUrl,
            @Value("${AMC_SERVICE_URL:http://localhost:8084}") String amcServiceUrl,
            @Value("${COMMERCE_SERVICE_URL:http://localhost:8083}") String commerceServiceUrl) {

        return builder.routes()
                .route("auth-service", r -> r.path(
                                "/api/v1/auth",
                                "/api/v1/auth/**")
                        .uri(authServiceUrl))
                .route("crm-service", r -> r.path(
                                "/api/v1/categories",
                                "/api/v1/categories/**",
                                "/api/v1/subcategories",
                                "/api/v1/subcategories/**",
                                "/api/v1/leads",
                                "/api/v1/leads/**",
                                "/api/v1/admin/categories",
                                "/api/v1/admin/categories/**",
                                "/api/v1/admin/subcategories",
                                "/api/v1/admin/subcategories/**",
                                "/api/v1/admin/vendors",
                                "/api/v1/admin/vendors/**")
                        .uri(crmServiceUrl))
                .route("amc-service", r -> r.path(
                                "/api/v1/amc-plans",
                                "/api/v1/amc-plans/**",
                                "/api/v1/amc-subscriptions",
                                "/api/v1/amc-subscriptions/**",
                                "/api/v1/admin/amc-plans",
                                "/api/v1/admin/amc-plans/**")
                        .uri(amcServiceUrl))
                .route("commerce-service", r -> r.path(
                                "/api/v1/orders",
                                "/api/v1/orders/**",
                                "/api/v1/admin/products",
                                "/api/v1/admin/products/**",
                                "/uploads",
                                "/uploads/**")
                        .uri(commerceServiceUrl))
                .build();
    }
}
