package com.roombooking.service;

import com.roombooking.dao.CustomerDAO;
import com.roombooking.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerDAO customerDAO;

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService(customerDAO);
    }

    @Test
    void testGetAllCustomers() {
        Customer c1 = new Customer();
        Customer c2 = new Customer();
        when(customerDAO.findAll()).thenReturn(Arrays.asList(c1, c2));

        List<Customer> result = customerService.getAllCustomers();

        assertEquals(2, result.size());
        verify(customerDAO).findAll();
    }

    @Test
    void testSearchCustomers() {
        String kw = "John";
        Customer c1 = new Customer();
        when(customerDAO.search(kw)).thenReturn(Arrays.asList(c1));

        List<Customer> result = customerService.searchCustomers(kw);

        assertEquals(1, result.size());
        verify(customerDAO).search(kw);
    }

    @Test
    void testSaveCustomer() {
        Customer customer = new Customer();
        customer.setName("Jane Doe");
        when(customerDAO.save(customer)).thenReturn(customer);

        Customer result = customerService.saveCustomer(customer);

        assertNotNull(result);
        assertEquals("Jane Doe", result.getName());
        verify(customerDAO).save(customer);
    }

    @Test
    void testGetCustomerById() {
        Customer customer = new Customer();
        customer.setId(10);
        when(customerDAO.findById(10)).thenReturn(Optional.of(customer));

        Optional<Customer> result = customerService.getCustomerById(10);

        assertTrue(result.isPresent());
        assertEquals(10, result.get().getId());
    }
}
