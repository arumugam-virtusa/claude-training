package com.marketscope.domain.marketdata;

import java.math.BigDecimal;

/**
 * A static price source with a configurable random-walk on a scheduled tick — used for
 * portfolio valuation and statistics (business-case.md §6.2). This is a stub: no real exchange
 * connectivity, per the explicit out-of-scope list in docs/business-case.md §6 and
 * specs/app_spec.md §2.
 *
 * The implementation (in com.marketscope.catalog.service) is the single source of truth for
 * both "current quote" and "previous close" — analytics' dailyPercentChange (AC-10) reads
 * previousClose from here rather than recomputing it from order history (see
 * src/main/java/com/marketscope/analytics/CLAUDE.md).
 */
public interface MarketDataFeed {

    /**
     * @return the current simulated quote for a symbol, or null if the symbol is unknown.
     */
    BigDecimal currentQuote(String symbol);

    /**
     * @return the simulated previous-close quote for a symbol (the snapshot taken at the prior
     * scheduled tick), or null if the symbol is unknown or has no prior tick yet.
     */
    BigDecimal previousClose(String symbol);
}
