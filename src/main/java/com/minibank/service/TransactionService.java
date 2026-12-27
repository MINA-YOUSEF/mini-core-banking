package com.minibank.service;

import com.minibank.exception.BusinessRuleException;
import com.minibank.exception.InactiveAccountException;
import com.minibank.exception.InsufficientFundsException;
import com.minibank.exception.InvalidRequestException;
import com.minibank.exception.ResourceNotFoundException;
import com.minibank.model.Account;
import com.minibank.model.Transaction;
import com.minibank.model.TransactionType;
import com.minibank.repository.AccountRepository;
import com.minibank.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);

    private final AccountRepository accounts;
    private final TransactionRepository transactions;

    public TransactionService(AccountRepository accounts, TransactionRepository transactions) {
        this.accounts = accounts;
        this.transactions = transactions;
    }

    @Transactional
    public Transaction deposit(long accountId, BigDecimal amount, String description) {
        requirePositive(amount);
        Account account = lock(accountId);
        requireActive(account);
        accounts.updateBalance(accountId, account.balance().add(amount));
        return record(null, accountId, amount, TransactionType.DEPOSIT, description);
    }

    @Transactional
    public Transaction withdraw(long accountId, BigDecimal amount, String description) {
        requirePositive(amount);
        Account account = lock(accountId);
        requireActive(account);
        requireFunds(account, amount);
        accounts.updateBalance(accountId, account.balance().subtract(amount));
        return record(accountId, null, amount, TransactionType.WITHDRAWAL, description);
    }

    @Transactional
    public Transaction transfer(long fromId, long toId, BigDecimal amount, String description) {
        requirePositive(amount);
        if (fromId == toId) {
            throw new BusinessRuleException("Cannot transfer to the same account");
        }
        // Always lock the lower id first so that two opposite transfers cannot deadlock.
        Account first = lock(Math.min(fromId, toId));
        Account second = lock(Math.max(fromId, toId));
        Account source = first.accountId() == fromId ? first : second;
        Account target = first.accountId() == fromId ? second : first;

        requireActive(source);
        requireActive(target);
        requireFunds(source, amount);

        accounts.updateBalance(fromId, source.balance().subtract(amount));
        accounts.updateBalance(toId, target.balance().add(amount));
        return record(fromId, toId, amount, TransactionType.TRANSFER, description);
    }

    public Transaction get(long id) {
        return transactions.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction " + id + " not found"));
    }

    public List<Transaction> history(long accountId, TransactionType type, LocalDate from, LocalDate to) {
        if (accounts.findById(accountId).isEmpty()) {
            throw new ResourceNotFoundException("Account " + accountId + " not found");
        }
        if (from != null && to != null && from.isAfter(to)) {
            throw new InvalidRequestException("'from' date must not be after 'to' date");
        }
        return transactions.search(accountId, type, from, to);
    }

    public List<Transaction> historyByAccountNumber(String number, TransactionType type,
                                                    LocalDate from, LocalDate to) {
        Account account = accounts.findByAccountNumber(number)
                .orElseThrow(() -> new ResourceNotFoundException("Account number not found"));
        return history(account.accountId(), type, from, to);
    }

    private Account lock(long accountId) {
        return accounts.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account " + accountId + " not found"));
    }

    private Transaction record(Long fromId, Long toId, BigDecimal amount, TransactionType type,
                               String description) {
        Transaction saved = transactions.insert(fromId, toId, amount, type, description);
        log.info("{} recorded transactionId={} fromAccountId={} toAccountId={}",
                type, saved.transactionId(), fromId, toId);
        return saved;
    }

    private void requirePositive(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0 || amount.stripTrailingZeros().scale() > 2) {
            throw new InvalidRequestException("Amount must be positive with at most 2 decimal places");
        }
    }

    private void requireActive(Account account) {
        if (!account.isActive()) {
            throw new InactiveAccountException("Account " + account.accountId() + " is inactive");
        }
    }

    private void requireFunds(Account account, BigDecimal amount) {
        if (!account.canCover(amount)) {
            throw new InsufficientFundsException("Insufficient funds in account " + account.accountId());
        }
    }
}
