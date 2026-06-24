package com.marketscope.domain.order;

import java.math.BigDecimal;

/**
 * Raised when a SELL order's quantity exceeds the customer's currently held quantity of that
 * symbol. Required for AC-09's portfolio math to remain consistent (see specs/order_spec.md,
 * "Notes for the Generator Agent" under AC-08).
 */
public class InsufficientHoldingsException extends RuntimeException {

    public InsufficientHoldingsException(String symbol, BigDecimal requested, BigDecimal held) {
        super(String.format(
                "Insufficient holdings of %s: requested %s, held %s",
                symbol, requested.toPlainString(), held.toPlainString()));
    }
}
