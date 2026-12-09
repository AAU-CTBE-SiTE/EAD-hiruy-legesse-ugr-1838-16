package org.example.microservices.order.controller;

import org.example.microservices.order.dto.CustomerOrdersDTO;
import org.example.microservices.order.model.Order;
import org.example.microservices.order.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
        return new ResponseEntity<>(orderService.saveOrder(order), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrderById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<?> getOrdersByCustomerId(
            @PathVariable String customerId,
            @RequestParam(value = "details", defaultValue = "false") boolean details) {
        if (details) {
            return ResponseEntity.ok(orderService.getCustomerWithOrders(customerId));
        }
        return ResponseEntity.ok(orderService.getOrdersByCustomerId(customerId));
    }

    @GetMapping("/customer/{customerId}/details")
    public ResponseEntity<CustomerOrdersDTO> getCustomerWithOrders(@PathVariable String customerId) {
        return ResponseEntity.ok(orderService.getCustomerWithOrders(customerId));
    }

    @GetMapping("/customer/{customerId}/count")
    public ResponseEntity<Map<String, Object>> countOrdersByCustomerId(@PathVariable String customerId) {
        return ResponseEntity.ok(Map.of(
                "customerId", customerId,
                "orderCount", orderService.countOrdersByCustomerId(customerId)
        ));
    }
}
