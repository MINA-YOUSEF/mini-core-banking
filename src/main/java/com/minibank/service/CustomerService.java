package com.minibank.service;

import com.minibank.exception.BusinessRuleException;
import com.minibank.exception.ResourceNotFoundException;
import com.minibank.model.Customer;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);

    private final CustomerRepository customers;
    private final AccountRepository accounts;

    public CustomerService(CustomerRepository customers, AccountRepository accounts) {
        this.customers = customers;
        this.accounts = accounts;
    }

    public Customer create(String fullName, String email, String nationalId) {
        Customer customer = customers.insert(fullName, email, nationalId);
        log.info("Customer created customerId={}", customer.customerId());
        return customer;
    }

    public Customer get(long id) {
        return customers.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer " + id + " not found"));
    }

    public List<Customer> getAll() {
        return customers.findAll();
    }

    @Transactional
    public Customer update(long id, String fullName, String email, String nationalId) {
        get(id);
        customers.update(id, fullName, email, nationalId);
        log.info("Customer updated customerId={}", id);
        return get(id);
    }

    @Transactional
    public void delete(long id) {
        get(id);
        if (!accounts.findByCustomerId(id).isEmpty()) {
            throw new BusinessRuleException("Customer " + id + " has accounts and cannot be deleted");
        }
        customers.delete(id);
        log.info("Customer deleted customerId={}", id);
    }
}
