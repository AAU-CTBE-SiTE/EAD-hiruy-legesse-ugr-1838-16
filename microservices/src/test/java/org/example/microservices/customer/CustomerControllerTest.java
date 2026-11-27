package org.example.microservices.customer;

import org.example.microservices.customer.controller.CustomerController;
import org.example.microservices.customer.model.Customer;
import org.example.microservices.customer.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerControllerTest {

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private CustomerController customerController;

    private Customer sampleCustomer;

    @BeforeEach
    void setUp() {
        sampleCustomer = new Customer("c1", "Abebe", "abebe@example.com");
    }

    @Test
    void testCreateCustomer() {
        when(customerService.saveCustomer(any(Customer.class))).thenReturn(sampleCustomer);

        ResponseEntity<Customer> response = customerController.createCustomer(sampleCustomer);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("c1", response.getBody().getId());
        assertEquals("Abebe", response.getBody().getName());
        verify(customerService, times(1)).saveCustomer(sampleCustomer);
    }

    @Test
    void testGetAllCustomers() {
        Customer customer2 = new Customer("c2", "Kebede", "kebede@example.com");
        when(customerService.getAllCustomers()).thenReturn(Arrays.asList(sampleCustomer, customer2));

        ResponseEntity<List<Customer>> response = customerController.getAllCustomers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        verify(customerService, times(1)).getAllCustomers();
    }

    @Test
    void testGetCustomerById() {
        when(customerService.getCustomerById("c1")).thenReturn(sampleCustomer);

        ResponseEntity<Customer> response = customerController.getCustomerById("c1");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("c1", response.getBody().getId());
        verify(customerService, times(1)).getCustomerById("c1");
    }

    @Test
    void testUpdateCustomer() {
        Customer updated = new Customer("c1", "Abebe Updated", "updated@example.com");
        when(customerService.updateCustomer(eq("c1"), any(Customer.class))).thenReturn(updated);

        ResponseEntity<Customer> response = customerController.updateCustomer("c1", updated);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Abebe Updated", response.getBody().getName());
        verify(customerService, times(1)).updateCustomer("c1", updated);
    }

    @Test
    void testDeleteCustomer() {
        doNothing().when(customerService).deleteCustomerById("c1");

        ResponseEntity<Void> response = customerController.deleteCustomer("c1");

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(customerService, times(1)).deleteCustomerById("c1");
    }
}
