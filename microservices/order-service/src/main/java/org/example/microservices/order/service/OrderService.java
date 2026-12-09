package org.example.microservices.order.service;

import org.example.microservices.exception.ResourceNotFoundException;
import org.example.microservices.exception.ServiceUnavailableException;
import org.example.microservices.order.dto.CustomerDTO;
import org.example.microservices.order.dto.CustomerOrdersDTO;
import org.example.microservices.order.dto.OrderResponseDTO;
import org.example.microservices.order.model.Order;
import org.example.microservices.order.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;

    @Value("${customer.service.url:http://customer-service/api/customers}")
    private String customerServiceUrl;

    public OrderService(OrderRepository orderRepository, RestTemplate restTemplate) {
        this.orderRepository = orderRepository;
        this.restTemplate = restTemplate;
    }

    public Order saveOrder(Order order) {
        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public Order getOrderById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + id));
    }

    public void deleteOrderById(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new ResourceNotFoundException("Order not found with id: " + id);
        }
        orderRepository.deleteById(id);
    }

    public List<Order> getOrdersByCustomerId(String customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    public long countOrdersByCustomerId(String customerId) {
        return orderRepository.countByCustomerId(customerId);
    }

    public CustomerOrdersDTO getCustomerWithOrders(String customerId) {
        CustomerDTO customerDTO;
        try {
            String url = customerServiceUrl + "/" + customerId;
            customerDTO = restTemplate.getForObject(url, CustomerDTO.class);
            if (customerDTO == null) {
                throw new ResourceNotFoundException("Customer not found with id: " + customerId);
            }
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new ResourceNotFoundException("Customer not found with id: " + customerId);
            }
            throw new ServiceUnavailableException("Error retrieving customer details: " + ex.getMessage(), ex);
        } catch (RestClientException ex) {
            throw new ServiceUnavailableException("Customer service is currently unavailable: " + customerServiceUrl, ex);
        }

        List<OrderResponseDTO> orderDTOs = orderRepository.findByCustomerId(customerId).stream()
                .map(o -> new OrderResponseDTO(o.getId(), o.getProductName(), o.getQuantity(), o.getPrice()))
                .collect(Collectors.toList());

        return new CustomerOrdersDTO(customerDTO, orderDTOs);
    }
}
