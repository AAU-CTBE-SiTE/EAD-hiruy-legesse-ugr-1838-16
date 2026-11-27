package org.example.microservices.order;

import org.example.microservices.order.controller.OrderController;
import org.example.microservices.order.dto.CustomerDTO;
import org.example.microservices.order.dto.CustomerOrdersDTO;
import org.example.microservices.order.dto.OrderResponseDTO;
import org.example.microservices.order.model.Order;
import org.example.microservices.order.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderController orderController;

    private Order sampleOrder;

    @BeforeEach
    void setUp() {
        sampleOrder = new Order(1L, "Laptop", 1, 50000.0, "c1");
    }

    @Test
    void testCreateOrder() {
        when(orderService.saveOrder(any(Order.class))).thenReturn(sampleOrder);

        ResponseEntity<Order> response = orderController.createOrder(sampleOrder);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("Laptop", response.getBody().getProductName());
        verify(orderService, times(1)).saveOrder(sampleOrder);
    }

    @Test
    void testGetAllOrders() {
        Order order2 = new Order(2L, "Mouse", 2, 1500.0, "c1");
        when(orderService.getAllOrders()).thenReturn(Arrays.asList(sampleOrder, order2));

        ResponseEntity<List<Order>> response = orderController.getAllOrders();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        verify(orderService, times(1)).getAllOrders();
    }

    @Test
    void testGetOrderById() {
        when(orderService.getOrderById(1L)).thenReturn(sampleOrder);

        ResponseEntity<Order> response = orderController.getOrderById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(orderService, times(1)).getOrderById(1L);
    }

    @Test
    void testDeleteOrder() {
        doNothing().when(orderService).deleteOrderById(1L);

        ResponseEntity<Void> response = orderController.deleteOrder(1L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(orderService, times(1)).deleteOrderById(1L);
    }

    @Test
    void testGetOrdersByCustomerId_ListOnly() {
        when(orderService.getOrdersByCustomerId("c1")).thenReturn(Collections.singletonList(sampleOrder));

        ResponseEntity<?> response = orderController.getOrdersByCustomerId("c1", false);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof List);
        @SuppressWarnings("unchecked")
        List<Order> list = (List<Order>) response.getBody();
        assertEquals(1, list.size());
        assertEquals("Laptop", list.get(0).getProductName());
    }

    @Test
    void testGetOrdersByCustomerId_WithDetails() {
        CustomerDTO customerDTO = new CustomerDTO("c1", "Abebe", "abebe@example.com");
        OrderResponseDTO orderDTO = new OrderResponseDTO(1L, "Laptop", 1, 50000.0);
        CustomerOrdersDTO responseDTO = new CustomerOrdersDTO(customerDTO, Collections.singletonList(orderDTO));

        when(orderService.getCustomerWithOrders("c1")).thenReturn(responseDTO);

        ResponseEntity<?> response = orderController.getOrdersByCustomerId("c1", true);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody() instanceof CustomerOrdersDTO);
        CustomerOrdersDTO body = (CustomerOrdersDTO) response.getBody();
        assertEquals("Abebe", body.getCustomer().getName());
        assertEquals(1, body.getOrders().size());
    }

    @Test
    void testGetCustomerWithOrders_DetailsEndpoint() {
        CustomerDTO customerDTO = new CustomerDTO("c1", "Abebe", "abebe@example.com");
        OrderResponseDTO orderDTO = new OrderResponseDTO(1L, "Laptop", 1, 50000.0);
        CustomerOrdersDTO responseDTO = new CustomerOrdersDTO(customerDTO, Collections.singletonList(orderDTO));

        when(orderService.getCustomerWithOrders("c1")).thenReturn(responseDTO);

        ResponseEntity<CustomerOrdersDTO> response = orderController.getCustomerWithOrders("c1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Abebe", response.getBody().getCustomer().getName());
        assertEquals(1, response.getBody().getOrders().size());
    }
}
