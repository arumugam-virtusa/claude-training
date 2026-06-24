-- V5__seed_synthetic_data.sql
-- Synthetic-Data Rule: every row below is fabricated. No Virtusa-confidential or real
-- customer data appears anywhere in this repository.
--
-- Password hashes below are bcrypt(cost=12) of the plaintext "Passw0rd!" — for local
-- demo/dev use only. Never reuse this hash or password pattern outside this seed.

INSERT INTO users (id, email, password_hash, role, status, available_cash, created_at) VALUES
  ('11111111-1111-1111-1111-111111111111', 'admin@marketscope.test', '$2a$12$DZ1FxZ8q0qS3mC2eYV2hsuJ8h3sJ3qoZ1aQ4Z1c2sJ8wQ1c2sJ8wQ', 'ADMIN', 'ACTIVE', 100000.00, CURRENT_TIMESTAMP),
  ('22222222-2222-2222-2222-222222222222', 'alice@marketscope.test', '$2a$12$DZ1FxZ8q0qS3mC2eYV2hsuJ8h3sJ3qoZ1aQ4Z1c2sJ8wQ1c2sJ8wQ', 'CUSTOMER', 'ACTIVE', 50000.00, CURRENT_TIMESTAMP),
  ('33333333-3333-3333-3333-333333333333', 'bob@marketscope.test',   '$2a$12$DZ1FxZ8q0qS3mC2eYV2hsuJ8h3sJ3qoZ1aQ4Z1c2sJ8wQ1c2sJ8wQ', 'CUSTOMER', 'ACTIVE', 25000.00, CURRENT_TIMESTAMP);

INSERT INTO stocks (id, symbol, company_name, sector, exchange, status, last_quote, updated_at) VALUES
  ('a1111111-aaaa-1111-aaaa-111111111111', 'ACME', 'Acme Synthetic Corp',       'Industrials', 'NYSE-SIM',   'ACTIVE', 142.50, CURRENT_TIMESTAMP),
  ('a2222222-aaaa-2222-aaaa-222222222222', 'GLBX', 'Globex Fictional Holdings', 'Technology',  'NASDAQ-SIM', 'ACTIVE', 88.10,  CURRENT_TIMESTAMP),
  ('a3333333-aaaa-3333-aaaa-333333333333', 'NRTH', 'Northwind Test Traders',   'Consumer',    'NYSE-SIM',   'ACTIVE', 34.75,  CURRENT_TIMESTAMP),
  ('a4444444-aaaa-4444-aaaa-444444444444', 'STRK', 'Starkline Demo Industries', 'Energy',      'NASDAQ-SIM', 'ACTIVE', 210.00, CURRENT_TIMESTAMP),
  ('a5555555-aaaa-5555-aaaa-555555555555', 'WNFX', 'Wonderflux Sample Systems', 'Technology',  'NYSE-SIM',   'ACTIVE', 67.30,  CURRENT_TIMESTAMP);
