package org.example.microservices.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication(
        scanBasePackages = {
                "org.example.microservices.ai",
                "org.example.microservices.exception"
        }
)
@EnableDiscoveryClient
public class AiQaServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiQaServiceApplication.class, args);
    }
}
