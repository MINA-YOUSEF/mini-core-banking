package com.minibank.service;

import com.minibank.exception.ResourceNotFoundException;
import com.minibank.model.Account;
import com.minibank.model.AccountStatus;
import com.minibank.repository.AccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AccountService {

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);

    private final AccountRepository accounts;
    private final CustomerService customerService;

    public AccountService(AccountRepository accounts, CustomerService customerService) {
        this.accounts = accounts;
        this.customerService = customerService;
    }

    public Account create(long customerId) {
        customerService.get(customerId);
        Account account = accounts.insert(customerId);
        log.info("Account created accountId={} customerId={}", account.accountId(), customerId);
        return account;
    }

    public Account get(long id) {
        return accounts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account " + id + " not found"));
    }

    public List<Account> getByCustomer(long customerId) {
        customerService.get(customerId);
        return accounts.findByCustomerId(customerId);
    }

    @Transactional
    public Account changeStatus(long id, AccountStatus status) {
        get(id);
        accounts.updateStatus(id, status);
        log.info("Account status changed accountId={} status={}", id, status);
        return get(id);
    }
}
