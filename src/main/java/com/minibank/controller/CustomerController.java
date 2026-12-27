package com.minibank.controller;

import com.minibank.dto.CustomerRequest;
import com.minibank.dto.CustomerResponse;
import com.minibank.model.Account;
import com.minibank.service.AccountService;
import com.minibank.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customers;
    private final AccountService accounts;

    public CustomerController(CustomerService customers, AccountService accounts) {
        this.customers = customers;
        this.accounts = accounts;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse create(@Valid @RequestBody CustomerRequest r) {
        return CustomerResponse.from(customers.create(r.fullName(), r.email(), r.nationalId()));
    }

    @GetMapping
    public List<CustomerResponse> getAll() {
        return customers.getAll().stream().map(CustomerResponse::from).toList();
    }

    @GetMapping("/{id}")
    public CustomerResponse get(@PathVariable long id) {
        return CustomerResponse.from(customers.get(id));
    }

    @PutMapping("/{id}")
    public CustomerResponse update(@PathVariable long id, @Valid @RequestBody CustomerRequest r) {
        return CustomerResponse.from(customers.update(id, r.fullName(), r.email(), r.nationalId()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        customers.delete(id);
    }

    @PostMapping("/{id}/accounts")
    @ResponseStatus(HttpStatus.CREATED)
    public Account createAccount(@PathVariable long id) {
        return accounts.create(id);
    }

    @GetMapping("/{id}/accounts")
    public List<Account> getAccounts(@PathVariable long id) {
        return accounts.getByCustomer(id);
    }
}
