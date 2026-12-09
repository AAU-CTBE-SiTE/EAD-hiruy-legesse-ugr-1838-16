package org.example.microservices.customer;

import org.example.microservices.customer.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:customerdb;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class CustomerServiceApplicationTests {

    @Autowired
    private CustomerRepository customerRepository;

    @Test
    void seedsUnifiedCustomersOnStartup() {
        assertEquals(3, customerRepository.count());
        assertTrue(customerRepository.findById("101").isPresent());
        assertTrue(customerRepository.findById("102").isPresent());
    }
}
