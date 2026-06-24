package com.marketscope.catalog.repository;

import com.marketscope.catalog.Stock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Deliberately exposes no method named delete*/remove* beyond the inherited JpaRepository ones,
 * which this codebase's service layer must never call for Stock (see
 * src/main/java/com/marketscope/catalog/CLAUDE.md and AC-03). Soft-delete is performed via
 * Stock.markDeleted() + save(), not repository.delete(...).
 *
 * tests/architecture/SoftDeleteOnlyTest.java asserts StockService never calls
 * StockRepository.delete*/deleteById on a Stock.
 */
public interface StockRepository extends JpaRepository<Stock, UUID> {

    Optional<Stock> findBySymbol(String symbol);

    boolean existsBySymbol(String symbol);

    List<Stock> findAllByStatus(Stock.StockStatus status);

    List<Stock> findAllBySectorAndStatus(String sector, Stock.StockStatus status);

    List<Stock> findAllByExchangeAndStatus(String exchange, Stock.StockStatus status);
}
