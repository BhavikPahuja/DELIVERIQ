package com.deliveriq;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class DeliverIqApplication {
    public static void main(String[] args) {
        SpringApplication.run(DeliverIqApplication.class, args);
    }
}
