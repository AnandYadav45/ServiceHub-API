package com.servicehub.common.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.TimeUnit;

@AutoConfiguration
@ConditionalOnClass(Caffeine.class)
@EnableCaching
public class CaffeineCacheConfig {


    @Bean
    @ConditionalOnMissingBean(CacheManager.class)
    public CacheManager cacheManager(){
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(500)
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .recordStats());

        // Categories change rarely — safe to cache for longer
        cacheManager.registerCustomCache(
                "categories",
                Caffeine.newBuilder()
                    .maximumSize(200)
                    .expireAfterWrite(1,TimeUnit.HOURS)
                    .recordStats()
                .build());

        cacheManager.registerCustomCache(
                "amcPlans",
                Caffeine.newBuilder()
                    .maximumSize(50)
                    .expireAfterWrite(1, TimeUnit.HOURS)
                    .recordStats()
                .build());

        cacheManager.registerCustomCache(
                "vendorSummaries",
                Caffeine.newBuilder()
                        .maximumSize(50)
                        .expireAfterWrite(1, TimeUnit.HOURS)
                        .recordStats()
                        .build()
        );

        cacheManager.registerCustomCache(
                "otpStore",
                Caffeine.newBuilder()
                        .maximumSize(1000)
                        .expireAfterWrite(2, TimeUnit.MINUTES)
                        .recordStats()
                        .build()
        );
        cacheManager.registerCustomCache(
                "otpAttempts",
                Caffeine.newBuilder()
                        .maximumSize(1000)
                        .expireAfterWrite(10, TimeUnit.MINUTES)
                        .recordStats()
                        .build()
        );

        cacheManager.registerCustomCache(
                "usersCache",
                Caffeine.newBuilder()
                        .maximumSize(200)
                        .expireAfterWrite(10,TimeUnit.MINUTES)
                        .recordStats()
                        .build()
        );

        return cacheManager;
    }

}
