package com.minibank.repository;

import com.minibank.model.Account;
import com.minibank.model.AccountStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class AccountRepository {

    private static final RowMapper<Account> MAPPER = (rs, rowNum) -> new Account(
            rs.getLong("account_id"),
            rs.getLong("customer_id"),
            rs.getString("account_number"),
            rs.getBigDecimal("balance"),
            AccountStatus.valueOf(rs.getString("status")),
            rs.getObject("created_at", OffsetDateTime.class));

    private final JdbcTemplate jdbc;

    public AccountRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Account insert(long customerId) {
        return jdbc.queryForObject("INSERT INTO accounts (customer_id) VALUES (?) RETURNING *",
                MAPPER, customerId);
    }

    public Optional<Account> findById(long id) {
        return jdbc.query("SELECT * FROM accounts WHERE account_id = ?", MAPPER, id).stream().findFirst();
    }

    /** Locks the row until the surrounding transaction ends. */
    public Optional<Account> findByIdForUpdate(long id) {
        return jdbc.query("SELECT * FROM accounts WHERE account_id = ? FOR UPDATE", MAPPER, id)
                .stream().findFirst();
    }

    public Optional<Account> findByAccountNumber(String accountNumber) {
        return jdbc.query("SELECT * FROM accounts WHERE account_number = ?", MAPPER, accountNumber)
                .stream().findFirst();
    }

    public List<Account> findByCustomerId(long customerId) {
        return jdbc.query("SELECT * FROM accounts WHERE customer_id = ? ORDER BY account_id",
                MAPPER, customerId);
    }

    public void updateBalance(long id, BigDecimal balance) {
        jdbc.update("UPDATE accounts SET balance = ? WHERE account_id = ?", balance, id);
    }

    public void updateStatus(long id, AccountStatus status) {
        jdbc.update("UPDATE accounts SET status = ? WHERE account_id = ?", status.name(), id);
    }
}
