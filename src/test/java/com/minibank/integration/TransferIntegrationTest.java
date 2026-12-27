package com.minibank.integration;

import com.minibank.model.Account;
import com.minibank.model.Customer;
import com.minibank.service.AccountService;
import com.minibank.service.CustomerService;
import com.minibank.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Needs the minibank_test database. Runs only when RUN_DB_TESTS=true. */
@SpringBootTest
@ActiveProfiles("test")
@EnabledIfEnvironmentVariable(named = "RUN_DB_TESTS", matches = "true")
class TransferIntegrationTest {

    @Autowired CustomerService customers;
    @Autowired AccountService accounts;
    @Autowired TransactionService transactions;

    private Account accountWith(String amount) {
        String unique = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        Customer customer = customers.create("Test User", unique + "@example.com", unique);
        Account account = accounts.create(customer.customerId());
        transactions.deposit(account.accountId(), new BigDecimal(amount), "setup");
        return account;
    }

    private BigDecimal balanceOf(Account account) {
        return accounts.get(account.accountId()).balance();
    }

    @Test
    void failedTransferLeavesBothBalancesUnchanged() {
        Account source = accountWith("100.00");
        Account target = accountWith("50.00");
        // 300 characters do not fit VARCHAR(255): the insert fails after both balances were updated.
        String tooLong = "x".repeat(300);

        assertThrows(DataIntegrityViolationException.class, () -> transactions.transfer(
                source.accountId(), target.accountId(), new BigDecimal("30.00"), tooLong));

        assertEquals(new BigDecimal("100.00"), balanceOf(source));
        assertEquals(new BigDecimal("50.00"), balanceOf(target));
    }

    @Test
    void concurrentWithdrawalsCannotOverdraw() throws InterruptedException {
        Account account = accountWith("100.00");
        Callable<Object> withdraw = () ->
                transactions.withdraw(account.accountId(), new BigDecimal("80.00"), "race");

        ExecutorService pool = Executors.newFixedThreadPool(2);
        int succeeded = 0;
        try {
            for (Future<Object> result : pool.invokeAll(List.of(withdraw, withdraw))) {
                try {
                    result.get();
                    succeeded++;
                } catch (ExecutionException expected) {
                    // one thread must fail with insufficient funds
                }
            }
        } finally {
            pool.shutdown();
        }

        assertEquals(1, succeeded);
        assertEquals(new BigDecimal("20.00"), balanceOf(account));
    }
}
