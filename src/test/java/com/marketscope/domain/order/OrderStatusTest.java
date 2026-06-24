package com.marketscope.domain.order;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("AC-07")
class OrderStatusTest {

    @Test
    @DisplayName("AC-07: PENDING can transition to EXECUTED, CANCELLED, or REJECTED")
    void pendingCanTransitionToAllTerminalStates() {
        assertTrue(OrderStatus.PENDING.canTransitionTo(OrderStatus.EXECUTED));
        assertTrue(OrderStatus.PENDING.canTransitionTo(OrderStatus.CANCELLED));
        assertTrue(OrderStatus.PENDING.canTransitionTo(OrderStatus.REJECTED));
    }

    @Test
    @DisplayName("AC-07: EXECUTED is terminal — no transition out is legal")
    void executedIsTerminal() {
        assertTrue(OrderStatus.EXECUTED.isTerminal());
        assertFalse(OrderStatus.EXECUTED.canTransitionTo(OrderStatus.PENDING));
        assertFalse(OrderStatus.EXECUTED.canTransitionTo(OrderStatus.CANCELLED));
        assertFalse(OrderStatus.EXECUTED.canTransitionTo(OrderStatus.REJECTED));
    }

    @Test
    @DisplayName("AC-07: CANCELLED is terminal — no transition out is legal")
    void cancelledIsTerminal() {
        assertTrue(OrderStatus.CANCELLED.isTerminal());
        assertFalse(OrderStatus.CANCELLED.canTransitionTo(OrderStatus.EXECUTED));
        assertFalse(OrderStatus.CANCELLED.canTransitionTo(OrderStatus.PENDING));
    }

    @Test
    @DisplayName("AC-07: REJECTED is terminal — no transition out is legal")
    void rejectedIsTerminal() {
        assertTrue(OrderStatus.REJECTED.isTerminal());
        assertFalse(OrderStatus.REJECTED.canTransitionTo(OrderStatus.EXECUTED));
        assertFalse(OrderStatus.REJECTED.canTransitionTo(OrderStatus.PENDING));
    }

    @Test
    @DisplayName("AC-07: PENDING cannot transition to itself")
    void pendingCannotTransitionToItself() {
        assertFalse(OrderStatus.PENDING.canTransitionTo(OrderStatus.PENDING));
    }
}
