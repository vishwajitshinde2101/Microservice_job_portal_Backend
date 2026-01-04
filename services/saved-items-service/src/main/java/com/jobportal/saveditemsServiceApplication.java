package com.jobportal.;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class saveditemsServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(saveditemsServiceApplication.class, args);
    }
}
