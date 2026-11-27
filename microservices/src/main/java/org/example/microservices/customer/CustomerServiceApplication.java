package org.example.microservices.customer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(
        scanBasePackages = {
                "org.example.microservices.customer",
                "org.example.microservices.exception"
        }
)
public class CustomerServiceApplication {

    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(CustomerServiceApplication.class);
        app.setAdditionalProfiles("customer");
        app.run(args);
    }
}
