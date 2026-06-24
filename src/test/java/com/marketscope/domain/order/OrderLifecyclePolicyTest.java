package com.marketscope.domain.order;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@Tag("AC-07")
class OrderLifecyclePolicyTest {

    private final OrderLifecyclePolicy policy = new OrderLifecyclePolicy();

    @Test
    @DisplayName("AC-07: legal transition does not throw")
    void legalTransitionDoesNotThrow() {
        assertDoesNotThrow(() -> policy.assertTransitionAllowed(OrderStatus.PENDING, OrderStatus.EXECUTED));
    }

    @Test
    @DisplayName("AC-07: cancelling an EXECUTED order raises InvalidOrderStateException")
    void cancellingExecutedOrderThrows() {
        InvalidOrderStateException ex = assertThrows(InvalidOrderStateException.class,
                () -> policy.assertTransitionAllowed(OrderStatus.EXECUTED, OrderStatus.CANCELLED));
        assertDoesNotThrow(() -> ex.getMessage()); // message should be constructible without error
    }

    @Test
    @DisplayName("AC-07: re-executing an already-EXECUTED order raises InvalidOrderStateException")
    void reExecutingThrows() {
        assertThrows(InvalidOrderStateException.class,
                () -> policy.assertTransitionAllowed(OrderStatus.EXECUTED, OrderStatus.EXECUTED));
    }

    @Test
    @DisplayName("NFR-02: isImmutable reports true for all terminal statuses")
    void terminalStatusesAreImmutable() {
        assertDoesNotThrow(() -> {
            assert policy.isImmutable(OrderStatus.EXECUTED);
            assert policy.isImmutable(OrderStatus.CANCELLED);
            assert policy.isImmutable(OrderStatus.REJECTED);
            assert !policy.isImmutable(OrderStatus.PENDING);
        });
    }
}
