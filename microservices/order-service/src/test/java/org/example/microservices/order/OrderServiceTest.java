package org.example.microservices.order;

import org.example.microservices.exception.ResourceNotFoundException;
import org.example.microservices.exception.ServiceUnavailableException;
import org.example.microservices.order.dto.CustomerDTO;
import org.example.microservices.order.dto.CustomerOrdersDTO;
import org.example.microservices.order.model.Order;
import org.example.microservices.order.repository.OrderRepository;
import org.example.microservices.order.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private OrderService orderService;

    private Order sampleOrder;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(orderService, "customerServiceUrl", "http://customer-service/api/customers");
        sampleOrder = new Order(4L, "Samsung 29", 1, 1299.99, "102");
    }

    @Test
    void testGetOrderById_Success() {
        when(orderRepository.findById(4L)).thenReturn(Optional.of(sampleOrder));
        Order found = orderService.getOrderById(4L);
        assertEquals("Samsung 29", found.getProductName());
    }

    @Test
    void testCountOrdersByCustomerId() {
        when(orderRepository.countByCustomerId("101")).thenReturn(3L);
        assertEquals(3L, orderService.countOrdersByCustomerId("101"));
    }

    @Test
    void testGetCustomerWithOrders_Success() {
        CustomerDTO customerDTO = new CustomerDTO("102", "Sara Tesfaye", "sara.102@example.com");
        when(restTemplate.getForObject("http://customer-service/api/customers/102", CustomerDTO.class))
                .thenReturn(customerDTO);
        when(orderRepository.findByCustomerId("102")).thenReturn(List.of(sampleOrder));

        CustomerOrdersDTO result = orderService.getCustomerWithOrders("102");

        assertEquals("Sara Tesfaye", result.getCustomer().getName());
        assertEquals(1, result.getOrders().size());
        assertEquals("Samsung 29", result.getOrders().get(0).getProductName());
    }

    @Test
    void testGetCustomerWithOrders_NotFound() {
        when(restTemplate.getForObject("http://customer-service/api/customers/999", CustomerDTO.class))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));
        assertThrows(ResourceNotFoundException.class, () -> orderService.getCustomerWithOrders("999"));
    }

    @Test
    void testGetCustomerWithOrders_ServiceUnavailable() {
        when(restTemplate.getForObject("http://customer-service/api/customers/102", CustomerDTO.class))
                .thenThrow(new RestClientException("Connection refused"));
        assertThrows(ServiceUnavailableException.class, () -> orderService.getCustomerWithOrders("102"));
    }
}
