package com.carrental.service;

import com.carrental.model.Customer;
import com.carrental.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;

/**
 * Database-backed service for managing customers.
 */
@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = Objects.requireNonNull(customerRepository, "customerRepository must not be null");
    }

    @Transactional
    public Customer addCustomer(Customer customer) {
        Objects.requireNonNull(customer, "customer must not be null");
        if (customerRepository.existsById(customer.getCustomerId())) {
            throw new IllegalArgumentException("Duplicate customer ID: " + customer.getCustomerId());
        }
        return customerRepository.save(customer);
    }

    public Optional<Customer> findById(String customerId) {
        if (customerId == null || customerId.isBlank()) {
            return Optional.empty();
        }
        return customerRepository.findById(customerId.trim());
    }
}
