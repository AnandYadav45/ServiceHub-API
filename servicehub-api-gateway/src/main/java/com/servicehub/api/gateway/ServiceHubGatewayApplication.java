package com.servicehub.api.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(
		scanBasePackages = {
				"com.servicehub.api.gateway",
				"com.servicehub.common"
	    }
//		exclude = {
//				DataSourceAutoConfiguration.class
//		}
)
public class ServiceHubGatewayApplication {
	
	public static void main(String[] args) {
		SpringApplication.run(ServiceHubGatewayApplication.class, args);
		System.out.println("ServiceHubGatewayApplication is running !!!!");
	}

}
