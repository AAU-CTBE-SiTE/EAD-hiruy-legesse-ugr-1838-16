package org.example.microservices.customer;

import org.example.microservices.customer.model.Customer;
import org.example.microservices.customer.repository.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication(
        scanBasePackages = {
                "org.example.microservices.customer",
                "org.example.microservices.exception"
        }
)
@EnableDiscoveryClient
public class CustomerServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner seedCustomers(CustomerRepository customerRepository) {
        return args -> {
            if (customerRepository.count() == 0) {
                customerRepository.saveAll(List.of(
                        new Customer("101", "Abebe Kebede", "abebe.101@example.com"),
                        new Customer("102", "Sara Tesfaye", "sara.102@example.com"),
                        new Customer("103", "Dawit Bekele", "dawit.103@example.com")
                ));
            }
        };
    }
}
