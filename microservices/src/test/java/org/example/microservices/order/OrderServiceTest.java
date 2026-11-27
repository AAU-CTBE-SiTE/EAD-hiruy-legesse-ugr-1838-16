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
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpStatus;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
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
        ReflectionTestUtils.setField(orderService, "customerServiceUrl", "http://localhost:8080/api/customers");
        sampleOrder = new Order(1L, "Laptop", 1, 50000.0, "c1");
    }

    @Test
    void testSaveOrder() {
        when(orderRepository.save(any(Order.class))).thenReturn(sampleOrder);

        Order saved = orderService.saveOrder(sampleOrder);

        assertNotNull(saved);
        assertEquals(1L, saved.getId());
        assertEquals("Laptop", saved.getProductName());
        verify(orderRepository, times(1)).save(sampleOrder);
    }

    @Test
    void testGetAllOrders() {
        Order order2 = new Order(2L, "Mouse", 2, 1500.0, "c1");
        when(orderRepository.findAll()).thenReturn(Arrays.asList(sampleOrder, order2));

        List<Order> orders = orderService.getAllOrders();

        assertEquals(2, orders.size());
        verify(orderRepository, times(1)).findAll();
    }

    @Test
    void testGetOrderById_Success() {
        when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));

        Order order = orderService.getOrderById(1L);

        assertNotNull(order);
        assertEquals("Laptop", order.getProductName());
        verify(orderRepository, times(1)).findById(1L);
    }

    @Test
    void testGetOrderById_NotFound() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> orderService.getOrderById(99L));
    }

    @Test
    void testDeleteOrderById_Success() {
        when(orderRepository.existsById(1L)).thenReturn(true);
        doNothing().when(orderRepository).deleteById(1L);

        orderService.deleteOrderById(1L);

        verify(orderRepository, times(1)).deleteById(1L);
    }

    @Test
    void testGetOrdersByCustomerId() {
        when(orderRepository.findByCustomerId("c1")).thenReturn(Collections.singletonList(sampleOrder));

        List<Order> orders = orderService.getOrdersByCustomerId("c1");

        assertEquals(1, orders.size());
        assertEquals("Laptop", orders.get(0).getProductName());
    }

    @Test
    void testGetCustomerWithOrders_Success() {
        CustomerDTO customerDTO = new CustomerDTO("c1", "Abebe", "abebe@example.com");
        when(restTemplate.getForObject("http://localhost:8080/api/customers/c1", CustomerDTO.class))
                .thenReturn(customerDTO);
        when(orderRepository.findByCustomerId("c1")).thenReturn(Collections.singletonList(sampleOrder));

        CustomerOrdersDTO result = orderService.getCustomerWithOrders("c1");

        assertNotNull(result);
        assertNotNull(result.getCustomer());
        assertEquals("Abebe", result.getCustomer().getName());
        assertEquals(1, result.getOrders().size());
        assertEquals("Laptop", result.getOrders().get(0).getProductName());
    }

    @Test
    void testGetCustomerWithOrders_CustomerNotFound() {
        when(restTemplate.getForObject("http://localhost:8080/api/customers/c1", CustomerDTO.class))
                .thenThrow(new HttpClientErrorException(HttpStatus.NOT_FOUND));

        assertThrows(ResourceNotFoundException.class, () -> orderService.getCustomerWithOrders("c1"));
    }

    @Test
    void testGetCustomerWithOrders_CommunicationFailure() {
        when(restTemplate.getForObject("http://localhost:8080/api/customers/c1", CustomerDTO.class))
                .thenThrow(new RestClientException("Connection refused"));

        assertThrows(ServiceUnavailableException.class, () -> orderService.getCustomerWithOrders("c1"));
    }
}
