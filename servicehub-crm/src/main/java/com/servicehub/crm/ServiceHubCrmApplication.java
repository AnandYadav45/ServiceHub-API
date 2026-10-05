package com.servicehub.crm;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableMethodSecurity
public class ServiceHubCrmApplication {
	
	public static void main(String[] args) {
		SpringApplication.run(ServiceHubCrmApplication.class, args);
	}

}
