package org.example.microservices.ai;

import org.example.microservices.ai.dto.AiAnswerResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = {
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:aidb;DB_CLOSE_DELAY=-1;MODE=MySQL",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "app.ai.fallback-when-unavailable=true"
})
class AiQaServiceIntegrationTests {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private org.example.microservices.ai.service.AiQaService aiQaService;

    @Test
    void queriesUnifiedDatabaseAndAnswersQuestions() {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS customers (id VARCHAR(50) PRIMARY KEY, name VARCHAR(150), email VARCHAR(150))");
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS products (id BIGINT PRIMARY KEY, name VARCHAR(150), category VARCHAR(100), price DOUBLE, stock INT)");
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS orders (id BIGINT PRIMARY KEY, product_name VARCHAR(150), quantity INT, price DOUBLE, customer_id VARCHAR(50))");

        jdbcTemplate.execute("MERGE INTO customers (id, name, email) KEY(id) VALUES ('101', 'Abebe Kebede', 'abebe.101@example.com')");
        jdbcTemplate.execute("MERGE INTO customers (id, name, email) KEY(id) VALUES ('102', 'Sara Tesfaye', 'sara.102@example.com')");
        jdbcTemplate.execute("MERGE INTO products (id, name, category, price, stock) KEY(id) VALUES (1, 'Samsung 29', 'Electronics', 1299.99, 15)");
        jdbcTemplate.execute("MERGE INTO orders (id, product_name, quantity, price, customer_id) KEY(id) VALUES (1, 'MacBook Pro 14', 1, 1999.00, '101')");
        jdbcTemplate.execute("MERGE INTO orders (id, product_name, quantity, price, customer_id) KEY(id) VALUES (2, 'Logitech MX Master 3S', 2, 99.99, '101')");
        jdbcTemplate.execute("MERGE INTO orders (id, product_name, quantity, price, customer_id) KEY(id) VALUES (3, 'Sony WH-1000XM5', 1, 349.99, '101')");
        jdbcTemplate.execute("MERGE INTO orders (id, product_name, quantity, price, customer_id) KEY(id) VALUES (4, 'Samsung 29', 1, 1299.99, '102')");

        AiAnswerResponse countAnswer = aiQaService.askQuestion("How many orders does customer 101 order?");
        assertTrue(countAnswer.answer().contains("3 order(s)"));

        AiAnswerResponse whoAnswer = aiQaService.askQuestion("Who orders what?");
        assertTrue(whoAnswer.answer().contains("Customer 102 has ordered Samsung 29"));
    }
}
