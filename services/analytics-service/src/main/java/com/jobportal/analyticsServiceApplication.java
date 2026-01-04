package com.jobportal.;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class analyticsServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(analyticsServiceApplication.class, args);
    }
}
