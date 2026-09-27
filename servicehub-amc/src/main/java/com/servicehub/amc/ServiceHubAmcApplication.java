package com.servicehub.amc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
        "com.servicehub.amc",
        "com.servicehub.common"
})
public class ServiceHubAmcApplication {
	
	public static void main(String[] args) {
		SpringApplication.run(ServiceHubAmcApplication.class, args);
	}

}
