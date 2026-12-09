package org.example.microservices.product;

import org.example.microservices.product.model.Product;
import org.example.microservices.product.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication(
        scanBasePackages = {
                "org.example.microservices.product",
                "org.example.microservices.exception"
        }
)
@EnableDiscoveryClient
public class ProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner seedProducts(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() == 0) {
                productRepository.saveAll(List.of(
                        new Product("Samsung 29", "Electronics", 1299.99, 15),
                        new Product("MacBook Pro 14", "Computers", 1999.00, 10),
                        new Product("Logitech MX Master 3S", "Accessories", 99.99, 40),
                        new Product("Sony WH-1000XM5", "Audio", 349.99, 25)
                ));
            }
        };
    }
}
