-- V3__create_watchlists.sql

CREATE TABLE watchlists (
    id          UUID PRIMARY KEY,
    owner_id    UUID NOT NULL,
    name        VARCHAR(255) NOT NULL,
    created_at  TIMESTAMP NOT NULL,
    updated_at  TIMESTAMP NOT NULL
);

CREATE TABLE watchlist_symbols (
    watchlist_id  UUID NOT NULL,
    symbol        VARCHAR(20) NOT NULL,
    FOREIGN KEY (watchlist_id) REFERENCES watchlists(id)
);

CREATE INDEX idx_watchlists_owner ON watchlists(owner_id);
CREATE INDEX idx_watchlist_symbols_watchlist ON watchlist_symbols(watchlist_id);
