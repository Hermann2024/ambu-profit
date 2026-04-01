package com.profitambu.cpam;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class CpamServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CpamServiceApplication.class, args);
    }
}