package com.servicehub.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@ComponentScan(basePackages = {
		"com.servicehub.auth",
		"com.servicehub.common"
})
@EnableJpaAuditing
public class ServiceHubAuthApplication {
	
	public static void main(String[] args) {
		SpringApplication.run(ServiceHubAuthApplication.class, args);
	}
}
