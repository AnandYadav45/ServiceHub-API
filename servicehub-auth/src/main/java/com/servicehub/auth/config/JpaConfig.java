package com.servicehub.auth.config;

import com.servicehub.common.config.AbstractJpaConfig;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.env.Environment;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;

import javax.sql.DataSource;

@Configuration
public class JpaConfig extends AbstractJpaConfig {
    @Override protected String getBasePackage() { return "com.servicehub.auth.entity"; }
    @Override protected String getSchema() { return "servicehub"; }

    @Override
    @Bean
    @DependsOn("flyway")
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource, Environment environment) {
        return super.entityManagerFactory(dataSource, environment);
    }
}
