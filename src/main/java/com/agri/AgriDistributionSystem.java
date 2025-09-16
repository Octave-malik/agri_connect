package com.agri;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication(
    exclude = {org.springframework.boot.autoconfigure.r2dbc.R2dbcAutoConfiguration.class}
)
@ComponentScan(basePackages = "com.agri")
public class AgriDistributionSystem {
    public static void main(String[] args) {
        SpringApplication.run(AgriDistributionSystem.class, args);
    }
}
