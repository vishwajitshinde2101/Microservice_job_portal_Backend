package com.jobportal.;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class companyServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(companyServiceApplication.class, args);
    }
}
