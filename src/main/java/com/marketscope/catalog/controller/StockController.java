package com.marketscope.catalog.controller;

import com.marketscope.catalog.Stock;
import com.marketscope.catalog.dto.StockDtos.StockResponse;
import com.marketscope.catalog.service.StockService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * specs/stock-catalog_spec.md. Browsing is open to both roles; mutation lives in
 * AdminStockController.
 */
@RestController
@RequestMapping("/api/stocks")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public List<StockResponse> search(
            @RequestParam(required = false) String sector,
            @RequestParam(required = false) String exchange,
            @RequestParam(defaultValue = "false") boolean includeDeleted) {
        return stockService.search(sector, exchange, includeDeleted).stream()
                .map(StockResponse::from)
                .toList();
    }

    @GetMapping("/{symbol}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public StockResponse detail(@PathVariable String symbol) {
        Stock stock = stockService.findBySymbol(symbol);
        return StockResponse.from(stock);
    }
}
