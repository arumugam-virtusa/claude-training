package com.marketscope.domain.order;

/**
 * Domain policy governing Order state transitions. This is the single authority service code
 * must call before mutating Order.status — see specs/order_spec.md AC-07 and
 * src/main/java/com/marketscope/order/CLAUDE.md.
 *
 * Plain Java, zero Spring dependencies — unit-testable without any application context.
 */
public class OrderLifecyclePolicy {

    /**
     * Validates the requested transition and throws if illegal. Callers must invoke this
     * before constructing any persistence write that changes Order.status.
     *
     * @throws InvalidOrderStateException if {@code from.canTransitionTo(to)} is false.
     */
    public void assertTransitionAllowed(OrderStatus from, OrderStatus to) {
        if (!from.canTransitionTo(to)) {
            throw new InvalidOrderStateException(from, to);
        }
    }

    /**
     * @return true if the given status is terminal and the owning Order entity must not be
     * mutated further in any field (NFR-02).
     */
    public boolean isImmutable(OrderStatus status) {
        return status.isTerminal();
    }
}
