package org.example.microservices.ai.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class UnifiedDatasetRepository {

    private final JdbcTemplate jdbcTemplate;

    public UnifiedDatasetRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<CustomerRow> findAllCustomers() {
        return jdbcTemplate.query(
                "SELECT id, name, email FROM customers ORDER BY id",
                (rs, rowNum) -> new CustomerRow(
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("email")
                )
        );
    }

    public List<OrderRow> findAllOrders() {
        return jdbcTemplate.query(
                "SELECT id, product_name, quantity, price, customer_id FROM orders ORDER BY id",
                (rs, rowNum) -> new OrderRow(
                        rs.getLong("id"),
                        rs.getString("product_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price"),
                        rs.getString("customer_id")
                )
        );
    }

    public List<ProductRow> findAllProducts() {
        return jdbcTemplate.query(
                "SELECT id, name, category, price, stock FROM products ORDER BY id",
                (rs, rowNum) -> new ProductRow(
                        rs.getLong("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getDouble("price"),
                        rs.getInt("stock")
                )
        );
    }

    public List<Map<String, Object>> findCustomerOrderRows() {
        return jdbcTemplate.queryForList(
                "SELECT c.id AS customer_id, c.name AS customer_name, o.product_name, o.quantity, o.price " +
                "FROM customers c LEFT JOIN orders o ON c.id = o.customer_id ORDER BY c.id, o.id"
        );
    }

    public record CustomerRow(String id, String name, String email) {
    }

    public record OrderRow(Long id, String productName, int quantity, double price, String customerId) {
    }

    public record ProductRow(Long id, String name, String category, double price, int stock) {
    }
}
