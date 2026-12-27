package com.minibank.service;

import com.minibank.exception.InactiveAccountException;
import com.minibank.exception.InsufficientFundsException;
import com.minibank.exception.InvalidRequestException;
import com.minibank.exception.ResourceNotFoundException;
import com.minibank.model.Account;
import com.minibank.model.AccountStatus;
import com.minibank.model.Transaction;
import com.minibank.model.TransactionType;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock AccountRepository accounts;
    @Mock TransactionRepository transactions;
    @InjectMocks TransactionService service;

    private void givenAccount(long id, String balance, AccountStatus status) {
        Account account = new Account(id, 1, "MB" + id, new BigDecimal(balance), status, OffsetDateTime.now());
        when(accounts.findByIdForUpdate(id)).thenReturn(Optional.of(account));
    }

    private void givenInsertSucceeds() {
        when(transactions.insert(any(), any(), any(), any(), any())).thenReturn(new Transaction(
                1, null, null, BigDecimal.ONE, TransactionType.DEPOSIT, OffsetDateTime.now(), null));
    }

    @Test
    void depositAddsToBalance() {
        givenAccount(1, "100.00", AccountStatus.ACTIVE);
        givenInsertSucceeds();

        service.deposit(1, new BigDecimal("50.00"), null);

        verify(accounts).updateBalance(1, new BigDecimal("150.00"));
    }

    @Test
    void withdrawalSubtractsFromBalance() {
        givenAccount(1, "100.00", AccountStatus.ACTIVE);
        givenInsertSucceeds();

        service.withdraw(1, new BigDecimal("100.00"), null);

        verify(accounts).updateBalance(1, new BigDecimal("0.00"));
    }

    @Test
    void withdrawalWithInsufficientBalanceFails() {
        givenAccount(1, "10.00", AccountStatus.ACTIVE);

        assertThrows(InsufficientFundsException.class,
                () -> service.withdraw(1, new BigDecimal("10.01"), null));
        verifyNoInteractions(transactions);
    }

    @Test
    void inactiveAccountIsRejected() {
        givenAccount(1, "100.00", AccountStatus.INACTIVE);

        assertThrows(InactiveAccountException.class, () -> service.withdraw(1, BigDecimal.ONE, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-5", "1.001"})
    void invalidAmountIsRejected(String amount) {
        assertThrows(InvalidRequestException.class,
                () -> service.deposit(1, new BigDecimal(amount), null));
        verifyNoInteractions(accounts, transactions);
    }

    @Test
    void unknownAccountIsRejected() {
        when(accounts.findByIdForUpdate(99)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.deposit(99, BigDecimal.ONE, null));
    }

    @Test
    void transferMovesMoneyBetweenAccounts() {
        givenAccount(1, "100.00", AccountStatus.ACTIVE);
        givenAccount(2, "20.00", AccountStatus.ACTIVE);
        givenInsertSucceeds();

        service.transfer(2, 1, new BigDecimal("5.00"), null);

        verify(accounts).updateBalance(2, new BigDecimal("15.00"));
        verify(accounts).updateBalance(1, new BigDecimal("105.00"));
    }
}
