package com.marketscope.catalog.service;

public class SymbolAlreadyExistsException extends RuntimeException {
    public SymbolAlreadyExistsException(String symbol) {
        super("A stock with symbol " + symbol + " already exists.");
    }
}
