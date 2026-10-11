package com.servicehub.auth.config;

import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.jdbc.autoconfigure.DataSourceProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;
import java.sql.Connection;

@Configuration
public class DataSourceConfig {
    private static final Logger log = LoggerFactory.getLogger(DataSourceConfig.class);

    @Bean
    public DataSource dataSource(DataSourceProperties properties){
        HikariDataSource dataSource = properties.initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();

//        dataSource.setMaximumPoolSize(5);
//        dataSource.setMinimumIdle(2);
//        dataSource.setConnectionTimeout(20000);
//        dataSource.setIdleTimeout(300000);
//        dataSource.setMaxLifetime(1200000);
//        dataSource.setLeakDetectionThreshold(30000);

        return dataSource;
    }

    @Bean
    public CommandLineRunner databaseConnectionCheck(DataSource dataSource) {
        return args -> {
            try (Connection connection = dataSource.getConnection()) {

                log.info("========================================");
                log.info("DATABASE CONNECTION SUCCESSFUL");
                log.info("Database URL      : {}", connection.getMetaData().getURL());
                log.info("Database Product   : {}",
                        connection.getMetaData().getDatabaseProductName());
                log.info("Database Version   : {}",
                        connection.getMetaData().getDatabaseProductVersion());
                log.info("========================================");

            } catch (Exception e) {
                log.error("========================================");
                log.error("DATABASE CONNECTION FAILED", e);
                log.error("========================================");
            }
        };
    }
}
