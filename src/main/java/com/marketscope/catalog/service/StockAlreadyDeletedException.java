package com.marketscope.catalog.service;

public class StockAlreadyDeletedException extends RuntimeException {
    public StockAlreadyDeletedException(String symbol) {
        super("Stock " + symbol + " is DELETED and cannot be updated. Reactivation is out of scope for this capstone.");
    }
}
