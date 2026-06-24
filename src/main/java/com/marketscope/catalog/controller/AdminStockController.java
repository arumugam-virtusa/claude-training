package com.marketscope.catalog.controller;

import com.marketscope.catalog.Stock;
import com.marketscope.catalog.dto.StockDtos.CreateStockRequest;
import com.marketscope.catalog.dto.StockDtos.StockResponse;
import com.marketscope.catalog.dto.StockDtos.UpdateStockRequest;
import com.marketscope.catalog.service.StockService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * specs/stock-catalog_spec.md AC-03. Every method is ADMIN-only, both via @PreAuthorize and
 * independently verified by tests/architecture/RoleBoundaryTest.java.
 */
@RestController
@RequestMapping("/api/admin/stocks")
@PreAuthorize("hasRole('ADMIN')")
public class AdminStockController {

    private final StockService stockService;

    public AdminStockController(StockService stockService) {
        this.stockService = stockService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StockResponse> create(@Valid @RequestBody CreateStockRequest request) {
        Stock stock = stockService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(StockResponse.from(stock));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public StockResponse update(@PathVariable UUID id, @RequestBody UpdateStockRequest request) {
        Stock stock = stockService.update(id, request);
        return StockResponse.from(stock);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> softDelete(@PathVariable UUID id) {
        stockService.softDelete(id);
        return ResponseEntity.noContent().build();
    }
}
