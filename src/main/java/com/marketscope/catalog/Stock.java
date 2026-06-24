package com.marketscope.catalog;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "stocks")
public class Stock {

    public enum StockStatus { ACTIVE, DELETED }

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false, unique = true)
    private String symbol;

    @Column(nullable = false)
    private String companyName;

    @Column(nullable = false)
    private String sector;

    @Column(nullable = false)
    private String exchange;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StockStatus status;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal lastQuote;

    @Column(nullable = false)
    private Instant updatedAt;

    protected Stock() {
        // JPA
    }

    public Stock(String symbol, String companyName, String sector, String exchange, BigDecimal lastQuote) {
        this.symbol = symbol.toUpperCase();
        this.companyName = companyName;
        this.sector = sector;
        this.exchange = exchange;
        this.status = StockStatus.ACTIVE;
        this.lastQuote = lastQuote;
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
        this.updatedAt = Instant.now();
    }

    public String getSector() {
        return sector;
    }

    public void setSector(String sector) {
        this.sector = sector;
        this.updatedAt = Instant.now();
    }

    public String getExchange() {
        return exchange;
    }

    public void setExchange(String exchange) {
        this.exchange = exchange;
        this.updatedAt = Instant.now();
    }

    public StockStatus getStatus() {
        return status;
    }

    // Soft-delete only: marks DELETED, never removes the row (AC-03). No method on this class
    // or its repository performs a hard delete.
    public void markDeleted() {
        this.status = StockStatus.DELETED;
        this.updatedAt = Instant.now();
    }

    public BigDecimal getLastQuote() {
        return lastQuote;
    }

    public void setLastQuote(BigDecimal lastQuote) {
        this.lastQuote = lastQuote;
        this.updatedAt = Instant.now();
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
