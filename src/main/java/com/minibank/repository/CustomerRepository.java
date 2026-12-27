package com.minibank.repository;

import com.minibank.model.Customer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class CustomerRepository {

    private static final RowMapper<Customer> MAPPER = (rs, rowNum) -> new Customer(
            rs.getLong("customer_id"),
            rs.getString("full_name"),
            rs.getString("email"),
            rs.getString("national_id"),
            rs.getObject("created_at", OffsetDateTime.class));

    private final JdbcTemplate jdbc;

    public CustomerRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public Customer insert(String fullName, String email, String nationalId) {
        return jdbc.queryForObject(
                "INSERT INTO customers (full_name, email, national_id) VALUES (?, ?, ?) RETURNING *",
                MAPPER, fullName, email, nationalId);
    }

    public Optional<Customer> findById(long id) {
        return jdbc.query("SELECT * FROM customers WHERE customer_id = ?", MAPPER, id).stream().findFirst();
    }

    public List<Customer> findAll() {
        return jdbc.query("SELECT * FROM customers ORDER BY customer_id", MAPPER);
    }

    public void update(long id, String fullName, String email, String nationalId) {
        jdbc.update("UPDATE customers SET full_name = ?, email = ?, national_id = ? WHERE customer_id = ?",
                fullName, email, nationalId, id);
    }

    public void delete(long id) {
        jdbc.update("DELETE FROM customers WHERE customer_id = ?", id);
    }
}
