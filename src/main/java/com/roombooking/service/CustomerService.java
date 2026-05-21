package com.roombooking.service;

import com.roombooking.dao.CustomerDAO;
import com.roombooking.model.Customer;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CustomerService {
    private static final Logger LOGGER = LoggerFactory.getLogger(CustomerService.class);
    private final CustomerDAO customerDAO;

    public CustomerService(CustomerDAO customerDAO) {
        this.customerDAO = customerDAO;
    }

    public CustomerService() {
        this(new CustomerDAO());
    }

    public List<Customer> getAllCustomers() {
        return customerDAO.findAll();
    }

    public List<Customer> searchCustomers(String keyword) {
        return customerDAO.search(keyword);
    }

    public Optional<Customer> getCustomerById(int id) {
        return customerDAO.findById(id);
    }

    public Customer saveCustomer(Customer customer) {
        LOGGER.info("Saving new customer: {}", customer.getName());
        return customerDAO.save(customer);
    }

    public void updateCustomer(Customer customer) {
        LOGGER.info("Updating customer ID: {}", customer.getId());
        customerDAO.update(customer);
    }

    public void deleteCustomer(int id) {
        LOGGER.info("Deleting customer ID: {}", id);
        customerDAO.delete(id);
    }
}
