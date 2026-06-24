package com.marketscope.domain.order;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Tag("AC-08")
class FundsCheckPolicyTest {

    private final FundsCheckPolicy policy = new FundsCheckPolicy();

    @Test
    @DisplayName("AC-08: BUY order exceeding available cash raises InsufficientFundsException")
    void buyExceedingAvailableCashThrows() {
        // 100 shares @ 10.00 = 1000.00, available cash = 500.00
        BigDecimal price = new BigDecimal("10.00");
        BigDecimal quantity = new BigDecimal("100");
        BigDecimal availableCash = new BigDecimal("500.00");

        InsufficientFundsException ex = assertThrows(InsufficientFundsException.class,
                () -> policy.assertSufficientFunds(price, quantity, availableCash));
        assertDoesNotThrow(ex::getMessage);
    }

    @Test
    @DisplayName("AC-08: BUY order exactly at available cash is allowed (boundary)")
    void buyExactlyAtAvailableCashIsAllowed() {
        BigDecimal price = new BigDecimal("10.00");
        BigDecimal quantity = new BigDecimal("100");
        BigDecimal availableCash = new BigDecimal("1000.00"); // exactly equal

        assertDoesNotThrow(() -> policy.assertSufficientFunds(price, quantity, availableCash));
    }

    @Test
    @DisplayName("AC-08: BUY order well under available cash is allowed")
    void buyUnderAvailableCashIsAllowed() {
        BigDecimal price = new BigDecimal("10.00");
        BigDecimal quantity = new BigDecimal("10");
        BigDecimal availableCash = new BigDecimal("5000.00");

        assertDoesNotThrow(() -> policy.assertSufficientFunds(price, quantity, availableCash));
    }

    @Test
    @DisplayName("Sibling rule: SELL order exceeding held quantity raises InsufficientHoldingsException")
    void sellExceedingHeldQuantityThrows() {
        assertThrows(InsufficientHoldingsException.class,
                () -> policy.assertSufficientHoldings("ACME", new BigDecimal("50"), new BigDecimal("20")));
    }

    @Test
    @DisplayName("Sibling rule: SELL order at exactly held quantity is allowed (boundary)")
    void sellAtExactlyHeldQuantityIsAllowed() {
        assertDoesNotThrow(() ->
                policy.assertSufficientHoldings("ACME", new BigDecimal("20"), new BigDecimal("20")));
    }
}
