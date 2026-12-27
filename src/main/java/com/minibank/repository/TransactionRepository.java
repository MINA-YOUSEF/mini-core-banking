package com.minibank.repository;

import com.minibank.model.Transaction;
import com.minibank.model.TransactionType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class TransactionRepository {

    private static final RowMapper<Transaction> MAPPER = (rs, rowNum) -> new Transaction(
            rs.getLong("transaction_id"),
            rs.getObject("from_account_id", Long.class),
            rs.getObject("to_account_id", Long.class),
            rs.getBigDecimal("amount"),
            TransactionType.valueOf(rs.getString("transaction_type")),
            rs.getObject("created_at", OffsetDateTime.class),
            rs.getString("description"));

    private final JdbcTemplate jdbc;

    public TransactionRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Transaction insert(Long fromId, Long toId, BigDecimal amount, TransactionType type,
                              String description) {
        return jdbc.queryForObject("""
                INSERT INTO transactions (from_account_id, to_account_id, amount, transaction_type, description)
                VALUES (?, ?, ?, ?, ?) RETURNING *
                """, MAPPER, fromId, toId, amount, type.name(), description);
    }

    public Optional<Transaction> findById(long id) {
        return jdbc.query("SELECT * FROM transactions WHERE transaction_id = ?", MAPPER, id)
                .stream().findFirst();
    }

    /** type, from and to are optional filters. Dates are whole UTC days and both ends are included. */
    public List<Transaction> search(long accountId, TransactionType type, LocalDate from, LocalDate to) {
        StringBuilder sql = new StringBuilder(
                "SELECT * FROM transactions WHERE (from_account_id = ? OR to_account_id = ?)");
        List<Object> params = new ArrayList<>(List.of(accountId, accountId));

        if (type != null) {
            sql.append(" AND transaction_type = ?");
            params.add(type.name());
        }
        if (from != null) {
            sql.append(" AND created_at >= ?");
            params.add(from.atStartOfDay().atOffset(ZoneOffset.UTC));
        }
        if (to != null) {
            sql.append(" AND created_at < ?");
            params.add(to.plusDays(1).atStartOfDay().atOffset(ZoneOffset.UTC));
        }
        sql.append(" ORDER BY created_at DESC, transaction_id DESC");
        return jdbc.query(sql.toString(), MAPPER, params.toArray());
    }
}
