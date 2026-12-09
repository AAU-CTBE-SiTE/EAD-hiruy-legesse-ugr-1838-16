package org.example.microservices.order;

import org.example.microservices.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = {
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:orderdb;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class OrderServiceApplicationTests {

    @Autowired
    private OrderRepository orderRepository;

    @Test
    void seedsUnifiedOrdersOnStartup() {
        assertEquals(6, orderRepository.count());
        assertEquals(3, orderRepository.countByCustomerId("101"));
        assertEquals("Samsung 29", orderRepository.findByCustomerId("102").get(0).getProductName());
    }
}
