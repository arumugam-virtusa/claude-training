package com.marketscope.domain.order;

import java.math.BigDecimal;

/**
 * Raised when a BUY order's total cost (quotePrice x quantity) exceeds the customer's
 * available cash. See specs/order_spec.md AC-08. All amounts are BigDecimal — see NFR-01.
 */
public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException(BigDecimal required, BigDecimal available) {
        super(String.format(
                "Insufficient funds: required %s, available %s",
                required.toPlainString(), available.toPlainString()));
    }
}
