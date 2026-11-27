package org.example.microservices.order.controller;

import org.example.microservices.order.dto.CustomerOrdersDTO;
import org.example.microservices.order.model.Order;
import org.example.microservices.order.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {
        Order savedOrder = orderService.saveOrder(order);
        return new ResponseEntity<>(savedOrder, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {
        List<Order> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        return ResponseEntity.ok(order);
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
            CustomerOrdersDTO customerOrders = orderService.getCustomerWithOrders(customerId);
            return ResponseEntity.ok(customerOrders);
        }
        List<Order> orders = orderService.getOrdersByCustomerId(customerId);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/customer/{customerId}/details")
    public ResponseEntity<CustomerOrdersDTO> getCustomerWithOrders(@PathVariable String customerId) {
        CustomerOrdersDTO customerOrders = orderService.getCustomerWithOrders(customerId);
        return ResponseEntity.ok(customerOrders);
    }
}
