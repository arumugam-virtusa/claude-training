package com.marketscope.domain.order;

/**
 * Raised whenever a requested Order status transition is not in the current status's
 * allowedNextStates() set — including any attempted transition out of a terminal state.
 * See specs/order_spec.md AC-07.
 */
public class InvalidOrderStateException extends RuntimeException {

    public InvalidOrderStateException(OrderStatus from, OrderStatus to) {
        super("Invalid order state transition: " + from + " -> " + to);
    }

    public InvalidOrderStateException(String message) {
        super(message);
    }
}
