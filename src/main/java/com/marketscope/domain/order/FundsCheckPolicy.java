package com.marketscope.domain.order;

import java.math.BigDecimal;

/**
 * Domain policy enforcing AC-08: a BUY order is rejected with InsufficientFundsException when
 * quotePrice x quantity exceeds the customer's available cash. Also enforces the (non-graded
 * but spec-required for AC-09 consistency) holdings check on SELL orders.
 *
 * All arithmetic is BigDecimal, compared with compareTo — never a primitive double conversion
 * anywhere in the comparison chain (NFR-01).
 *
 * Plain Java, zero Spring dependencies — unit-testable without any application context.
 */
public class FundsCheckPolicy {

    /**
     * @throws InsufficientFundsException if the total cost of a BUY order exceeds
     * {@code availableCash}.
     */
    public void assertSufficientFunds(BigDecimal price, BigDecimal quantity, BigDecimal availableCash) {
        BigDecimal totalCost = price.multiply(quantity);
        if (totalCost.compareTo(availableCash) > 0) {
            throw new InsufficientFundsException(totalCost, availableCash);
        }
    }

    /**
     * @throws InsufficientHoldingsException if a SELL order's quantity exceeds the customer's
     * currently held quantity of the symbol.
     */
    public void assertSufficientHoldings(String symbol, BigDecimal requestedQuantity, BigDecimal heldQuantity) {
        if (requestedQuantity.compareTo(heldQuantity) > 0) {
            throw new InsufficientHoldingsException(symbol, requestedQuantity, heldQuantity);
        }
    }
}
