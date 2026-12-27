-- Run once, right after 01_schema.sql.
INSERT INTO customers (full_name, email, national_id) VALUES
    ('Sara Adel', 'sara@example.com', 'DEMO000001'),
    ('Omar Nabil', 'omar@example.com', 'DEMO000002');

INSERT INTO accounts (customer_id, balance) VALUES (1, 4000.00), (2, 3000.00);

INSERT INTO transactions (from_account_id, to_account_id, amount, transaction_type, description) VALUES
    (NULL, 1, 5000.00, 'DEPOSIT',  'Opening deposit'),
    (NULL, 2, 2000.00, 'DEPOSIT',  'Opening deposit'),
    (1,    2, 1000.00, 'TRANSFER', 'Rent share');
