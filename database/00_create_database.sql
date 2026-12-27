-- Run once as the postgres superuser.
-- Replace the placeholder with your own local database password.
CREATE USER bank_user WITH PASSWORD 'REPLACE_WITH_A_STRONG_PASSWORD';
CREATE DATABASE minibank OWNER bank_user;
CREATE DATABASE minibank_test OWNER bank_user;
