-- SELECT with filtering and sorting
SELECT account_number, balance FROM accounts WHERE status = 'ACTIVE' ORDER BY balance DESC;

-- INNER JOIN
SELECT c.full_name, a.account_number, a.balance
FROM customers c
INNER JOIN accounts a ON a.customer_id = c.customer_id
ORDER BY c.full_name;

-- GROUP BY with aggregates
SELECT transaction_type, COUNT(*) AS total_count, SUM(amount) AS total_amount
FROM transactions
GROUP BY transaction_type
HAVING COUNT(*) >= 1;

-- INSERT, UPDATE, DELETE (rolled back so the sample data stays unchanged)
BEGIN;
INSERT INTO customers (full_name, email, national_id) VALUES ('Temp User', 'temp@example.com', 'TEMP000001');
UPDATE customers SET full_name = 'Temp Renamed' WHERE email = 'temp@example.com';
DELETE FROM customers WHERE email = 'temp@example.com';
ROLLBACK;

-- Transaction with COMMIT: a transfer
BEGIN;
SELECT account_id, balance FROM accounts WHERE account_id IN (1, 2) ORDER BY account_id FOR UPDATE;
UPDATE accounts SET balance = balance - 100 WHERE account_id = 1;
UPDATE accounts SET balance = balance + 100 WHERE account_id = 2;
INSERT INTO transactions (from_account_id, to_account_id, amount, transaction_type, description)
VALUES (1, 2, 100, 'TRANSFER', 'SQL demo');
COMMIT;

-- ROLLBACK: the change disappears
BEGIN;
UPDATE accounts SET balance = balance - 500 WHERE account_id = 1;
ROLLBACK;

-- Query plan. On a tiny table PostgreSQL correctly prefers a sequential scan over an index.
EXPLAIN ANALYZE
SELECT * FROM transactions WHERE from_account_id = 1 ORDER BY created_at DESC;
