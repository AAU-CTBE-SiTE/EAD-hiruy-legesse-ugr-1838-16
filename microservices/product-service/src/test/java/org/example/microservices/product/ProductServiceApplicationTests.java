package org.example.microservices.product;

import org.example.microservices.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:productdb;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ProductServiceApplicationTests {

    @Autowired
    private ProductRepository productRepository;

    @Test
    void seedsUnifiedProductsOnStartup() {
        assertEquals(4, productRepository.count());
        assertTrue(productRepository.findByNameIgnoreCase("Samsung 29").isPresent());
    }
}
