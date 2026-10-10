package com.servicehub.common.config;

import com.servicehub.common.exception.DownstreamServiceException;
import com.servicehub.common.interceptor.AuthPropagationInterceptor;
import com.servicehub.common.interceptor.CorrelationIdPropagationInterceptor;
import com.servicehub.common.interceptor.DownstreamErrorInterceptor;
import io.micrometer.observation.ObservationRegistry;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.util.TimeValue;
import org.apache.hc.core5.util.Timeout;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.annotation.Scope;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@AutoConfiguration(beforeName = "org.springframework.boot.restclient.autoconfigure.RestClientConfiguration")
@ConditionalOnClass({RestClient.class, HttpClients.class})
@EnableConfigurationProperties(RestClientProperties.class)
public class RestClientConfiguration {

    @Bean(destroyMethod = "close")
    @Lazy
    @ConditionalOnMissingBean(name = "serviceHttpClient")
    public CloseableHttpClient serviceHttpClient(RestClientProperties properties) {
        PoolingHttpClientConnectionManager connectionManager = PoolingHttpClientConnectionManagerBuilder.create()
                .setMaxConnTotal(properties.maxConnections())
                .setMaxConnPerRoute(properties.maxConnectionsPerRoute())
                .setDefaultConnectionConfig(
                        ConnectionConfig.custom()
                                .setConnectTimeout(Timeout.of(properties.connectTimeout()))
                                .setSocketTimeout(Timeout.of(properties.readTimeout()))
                                .setTimeToLive(TimeValue.of(properties.connectionTtl()))
                                .setValidateAfterInactivity(TimeValue.of(properties.validateAfterInactivity()))
                        .build())
                .build();

        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectionRequestTimeout(Timeout.of(properties.poolAcquireTimeout()))
                .setResponseTimeout(Timeout.of(properties.readTimeout()))
                .build();

        return HttpClients.custom()
                .setConnectionManager(connectionManager)
                .setDefaultRequestConfig(requestConfig)
                .evictExpiredConnections()
                .evictIdleConnections(Timeout.ofSeconds(30))
                .build();
    }


    @Bean
    @Scope("prototype")
    @ConditionalOnMissingBean
    public RestClient.Builder restClientBuilder(CloseableHttpClient serviceHttpClient,
                                                ObjectProvider<ObservationRegistry> observationRegistry) {
        RestClient.Builder builder = RestClient.builder()
                .requestFactory(new HttpComponentsClientHttpRequestFactory(serviceHttpClient))
                .requestInterceptor(new DownstreamErrorInterceptor())   // outermost: maps I/O failures
                .requestInterceptor(new CorrelationIdPropagationInterceptor())
                .requestInterceptor(new AuthPropagationInterceptor())
                .defaultStatusHandler(
                        HttpStatusCode::isError,
                        (request, response) -> {
                            throw DownstreamServiceException.forStatus(
                                    response.getStatusCode()
                            );
                });
        observationRegistry.ifAvailable(builder::observationRegistry);   // http.client.requests metrics
        return builder;
    }
}
