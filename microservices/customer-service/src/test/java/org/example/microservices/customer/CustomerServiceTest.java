package org.example.microservices.customer;

import org.example.microservices.customer.model.Customer;
import org.example.microservices.customer.repository.CustomerRepository;
import org.example.microservices.customer.service.CustomerService;
import org.example.microservices.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void testSaveAndGetCustomer() {
        Customer c = new Customer("101", "Abebe Kebede", "abebe.101@example.com");
        when(customerRepository.save(any(Customer.class))).thenReturn(c);
        when(customerRepository.findById("101")).thenReturn(Optional.of(c));

        Customer saved = customerService.saveCustomer(c);
        Customer found = customerService.getCustomerById("101");

        assertEquals("101", saved.getId());
        assertEquals("Abebe Kebede", found.getName());
    }

    @Test
    void testGetCustomerByIdNotFound() {
        when(customerRepository.findById("999")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> customerService.getCustomerById("999"));
    }

    @Test
    void testGetAllCustomers() {
        when(customerRepository.findAll()).thenReturn(List.of(
                new Customer("101", "Abebe Kebede", "abebe.101@example.com"),
                new Customer("102", "Sara Tesfaye", "sara.102@example.com")
        ));
        assertEquals(2, customerService.getAllCustomers().size());
    }
}
