package com.marketscope.domain.order;

import java.util.Set;

/**
 * Order lifecycle status. The transition table here is the single, total authority on which
 * transitions are legal — see specs/order_spec.md state machine diagram and AC-07.
 *
 * No service code may mutate Order.status without first calling canTransitionTo(...) on the
 * current status and checking the result.
 */
public enum OrderStatus {

    PENDING {
        @Override
        public Set<OrderStatus> allowedNextStates() {
            return Set.of(EXECUTED, CANCELLED, REJECTED);
        }
    },
    EXECUTED {
        @Override
        public Set<OrderStatus> allowedNextStates() {
            return Set.of(); // terminal — no transition out, ever
        }
    },
    CANCELLED {
        @Override
        public Set<OrderStatus> allowedNextStates() {
            return Set.of(); // terminal
        }
    },
    REJECTED {
        @Override
        public Set<OrderStatus> allowedNextStates() {
            return Set.of(); // terminal
        }
    };

    /**
     * @return the set of states this status may legally transition into.
     */
    public abstract Set<OrderStatus> allowedNextStates();

    /**
     * @return true if a transition from this status to {@code target} is legal.
     */
    public boolean canTransitionTo(OrderStatus target) {
        return allowedNextStates().contains(target);
    }

    /**
     * @return true if this status is terminal (EXECUTED, CANCELLED, or REJECTED) — once here,
     * no field on the owning Order entity may ever be mutated again (NFR-02).
     */
    public boolean isTerminal() {
        return allowedNextStates().isEmpty();
    }
}
