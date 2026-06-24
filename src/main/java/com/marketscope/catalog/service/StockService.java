package com.marketscope.catalog.service;

import com.marketscope.catalog.Stock;
import com.marketscope.catalog.dto.StockDtos.CreateStockRequest;
import com.marketscope.catalog.dto.StockDtos.UpdateStockRequest;
import com.marketscope.catalog.repository.StockRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

/**
 * specs/stock-catalog_spec.md AC-03. Soft-delete only — see Stock.markDeleted() and
 * StockRepository's deliberate absence of a hard-delete method.
 */
@Service
public class StockService {

    private final StockRepository stockRepository;

    public StockService(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    public List<Stock> search(String sector, String exchange, boolean includeDeleted) {
        if (includeDeleted) {
            return stockRepository.findAll();
        }
        if (sector != null) {
            return stockRepository.findAllBySectorAndStatus(sector, Stock.StockStatus.ACTIVE);
        }
        if (exchange != null) {
            return stockRepository.findAllByExchangeAndStatus(exchange, Stock.StockStatus.ACTIVE);
        }
        return stockRepository.findAllByStatus(Stock.StockStatus.ACTIVE);
    }

    public Stock findBySymbol(String symbol) {
        return stockRepository.findBySymbol(symbol.toUpperCase())
                .orElseThrow(() -> new NoSuchElementException("Stock not found: " + symbol));
    }

    @Transactional
    public Stock create(CreateStockRequest request) {
        String normalizedSymbol = request.symbol().toUpperCase();
        if (stockRepository.existsBySymbol(normalizedSymbol)) {
            throw new SymbolAlreadyExistsException(normalizedSymbol);
        }
        BigDecimal initialQuote = request.initialQuote() != null ? request.initialQuote() : BigDecimal.TEN;
        Stock stock = new Stock(normalizedSymbol, request.companyName(), request.sector(), request.exchange(), initialQuote);
        return stockRepository.save(stock);
    }

    @Transactional
    public Stock update(UUID id, UpdateStockRequest request) {
        Stock stock = stockRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Stock not found: " + id));
        if (stock.getStatus() == Stock.StockStatus.DELETED) {
            throw new StockAlreadyDeletedException(stock.getSymbol());
        }
        if (request.companyName() != null) {
            stock.setCompanyName(request.companyName());
        }
        if (request.sector() != null) {
            stock.setSector(request.sector());
        }
        if (request.exchange() != null) {
            stock.setExchange(request.exchange());
        }
        return stockRepository.save(stock);
    }

    /**
     * Soft-delete only. Never calls stockRepository.delete(...) or deleteById(...) — see AC-03.
     */
    @Transactional
    public void softDelete(UUID id) {
        Stock stock = stockRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Stock not found: " + id));
        stock.markDeleted();
        stockRepository.save(stock);
    }
}
