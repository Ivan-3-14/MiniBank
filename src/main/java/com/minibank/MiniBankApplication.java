package com.minibank;

import com.minibank.config.MinibankProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(MinibankProperties.class)
public class MiniBankApplication {
    public static void main(String[] args) {
        SpringApplication.run(MiniBankApplication.class, args);
    }
}
