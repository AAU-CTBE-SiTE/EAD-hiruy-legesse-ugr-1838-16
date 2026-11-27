package org.example.microservices.customer;

import org.example.microservices.customer.model.Customer;
import org.example.microservices.customer.repository.CustomerRepository;
import org.example.microservices.customer.service.CustomerService;
import org.example.microservices.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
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

    private Customer sampleCustomer;

    @BeforeEach
    void setUp() {
        sampleCustomer = new Customer("c1", "Abebe", "abebe@example.com");
    }

    @Test
    void testSaveCustomer() {
        when(customerRepository.save(any(Customer.class))).thenReturn(sampleCustomer);

        Customer saved = customerService.saveCustomer(sampleCustomer);

        assertNotNull(saved);
        assertEquals("c1", saved.getId());
        assertEquals("Abebe", saved.getName());
        assertEquals("abebe@example.com", saved.getEmail());
        verify(customerRepository, times(1)).save(sampleCustomer);
    }

    @Test
    void testGetAllCustomers() {
        Customer customer2 = new Customer("c2", "Kebede", "kebede@example.com");
        when(customerRepository.findAll()).thenReturn(Arrays.asList(sampleCustomer, customer2));

        List<Customer> customers = customerService.getAllCustomers();

        assertEquals(2, customers.size());
        verify(customerRepository, times(1)).findAll();
    }

    @Test
    void testGetCustomerById_Success() {
        when(customerRepository.findById("c1")).thenReturn(Optional.of(sampleCustomer));

        Customer customer = customerService.getCustomerById("c1");

        assertNotNull(customer);
        assertEquals("c1", customer.getId());
        verify(customerRepository, times(1)).findById("c1");
    }

    @Test
    void testGetCustomerById_NotFound() {
        when(customerRepository.findById("unknown")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> customerService.getCustomerById("unknown"));
        verify(customerRepository, times(1)).findById("unknown");
    }

    @Test
    void testUpdateCustomer_Success() {
        Customer updatedInfo = new Customer(null, "Abebe Updated", "newemail@example.com");
        when(customerRepository.findById("c1")).thenReturn(Optional.of(sampleCustomer));
        when(customerRepository.save(any(Customer.class))).thenReturn(sampleCustomer);

        Customer updated = customerService.updateCustomer("c1", updatedInfo);

        assertNotNull(updated);
        assertEquals("Abebe Updated", updated.getName());
        assertEquals("newemail@example.com", updated.getEmail());
        verify(customerRepository, times(1)).save(sampleCustomer);
    }

    @Test
    void testDeleteCustomerById_Success() {
        when(customerRepository.existsById("c1")).thenReturn(true);
        doNothing().when(customerRepository).deleteById("c1");

        customerService.deleteCustomerById("c1");

        verify(customerRepository, times(1)).deleteById("c1");
    }

    @Test
    void testDeleteCustomerById_NotFound() {
        when(customerRepository.existsById("unknown")).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> customerService.deleteCustomerById("unknown"));
        verify(customerRepository, never()).deleteById("unknown");
    }
}
