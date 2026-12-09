package org.example.microservices.order;

import org.example.microservices.order.model.Order;
import org.example.microservices.order.repository.OrderRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication(
        scanBasePackages = {
                "org.example.microservices.order",
                "org.example.microservices.exception"
        }
)
@EnableDiscoveryClient
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner seedOrders(OrderRepository orderRepository) {
        return args -> {
            if (orderRepository.count() == 0) {
                orderRepository.saveAll(List.of(
                        new Order("MacBook Pro 14", 1, 1999.00, "101"),
                        new Order("Logitech MX Master 3S", 2, 99.99, "101"),
                        new Order("Sony WH-1000XM5", 1, 349.99, "101"),
                        new Order("Samsung 29", 1, 1299.99, "102"),
                        new Order("Logitech MX Master 3S", 1, 99.99, "102"),
                        new Order("Samsung 29", 2, 1299.99, "103")
                ));
            }
        };
    }
}
