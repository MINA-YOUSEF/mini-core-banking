package com.minibank.controller;

import com.minibank.dto.AmountRequest;
import com.minibank.dto.BalanceResponse;
import com.minibank.dto.StatusRequest;
import com.minibank.model.Account;
import com.minibank.model.Transaction;
import com.minibank.model.TransactionType;
import com.minibank.service.AccountService;
import com.minibank.service.CsvExportService;
import com.minibank.service.TransactionService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/accounts/{id}")
public class AccountController {

    private final AccountService accounts;
    private final TransactionService transactions;
    private final CsvExportService csv;

    public AccountController(AccountService accounts, TransactionService transactions, CsvExportService csv) {
        this.accounts = accounts;
        this.transactions = transactions;
        this.csv = csv;
    }

    @GetMapping
    public Account get(@PathVariable long id) {
        return accounts.get(id);
    }

    @GetMapping("/balance")
    public BalanceResponse balance(@PathVariable long id) {
        return new BalanceResponse(id, accounts.get(id).balance());
    }

    @PatchMapping("/status")
    public Account changeStatus(@PathVariable long id, @Valid @RequestBody StatusRequest request) {
        return accounts.changeStatus(id, request.status());
    }

    @PostMapping("/deposit")
    @ResponseStatus(HttpStatus.CREATED)
    public Transaction deposit(@PathVariable long id, @Valid @RequestBody AmountRequest r) {
        return transactions.deposit(id, r.amount(), r.description());
    }

    @PostMapping("/withdraw")
    @ResponseStatus(HttpStatus.CREATED)
    public Transaction withdraw(@PathVariable long id, @Valid @RequestBody AmountRequest r) {
        return transactions.withdraw(id, r.amount(), r.description());
    }

    @GetMapping("/transactions")
    public List<Transaction> history(
            @PathVariable long id,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return transactions.history(id, type, from, to);
    }

    @GetMapping("/transactions/export")
    public void export(@PathVariable long id, HttpServletResponse response) throws IOException {
        List<Transaction> history = transactions.history(id, null, null, null);
        Path file = Files.createTempFile("transactions-", ".csv");
        try {
            csv.write(history, file);
            response.setContentType("text/csv;charset=UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=\"account-" + id + ".csv\"");
            try (InputStream in = Files.newInputStream(file)) {
                in.transferTo(response.getOutputStream());
            }
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
