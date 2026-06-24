-- V4__create_orders.sql
-- NFR-02: append-only — application code never issues UPDATE/DELETE against a row once
-- status = EXECUTED (enforced by OrderLifecyclePolicy + ExecutedOrderImmutabilityTest, not by
-- a database trigger, to keep the enforcement visible in application code per the AI-Native
-- engineering substrate's intent).

CREATE TABLE orders (
    id                  UUID PRIMARY KEY,
    customer_id         UUID NOT NULL,
    symbol              VARCHAR(20) NOT NULL,
    side                VARCHAR(10) NOT NULL,
    type                VARCHAR(10) NOT NULL,
    limit_price         DECIMAL(19,4),
    quantity            DECIMAL(19,8) NOT NULL,
    status              VARCHAR(20) NOT NULL,
    quote_at_execution  DECIMAL(19,4),
    created_at          TIMESTAMP NOT NULL,
    resolved_at         TIMESTAMP
);

CREATE INDEX idx_orders_customer ON orders(customer_id);
CREATE INDEX idx_orders_customer_symbol_status ON orders(customer_id, symbol, status);
CREATE INDEX idx_orders_status ON orders(status);
