-- V2__create_stocks.sql
-- AC-03: status is the only "removal" mechanism — no hard DELETE is ever issued against this table.

CREATE TABLE stocks (
    id            UUID PRIMARY KEY,
    symbol        VARCHAR(20) NOT NULL UNIQUE,
    company_name  VARCHAR(255) NOT NULL,
    sector        VARCHAR(100) NOT NULL,
    exchange      VARCHAR(50) NOT NULL,
    status        VARCHAR(20) NOT NULL,
    last_quote    DECIMAL(19,4) NOT NULL,
    updated_at    TIMESTAMP NOT NULL
);

CREATE INDEX idx_stocks_sector ON stocks(sector);
CREATE INDEX idx_stocks_exchange ON stocks(exchange);
