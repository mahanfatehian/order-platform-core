package com.orderprocessing.orderservice.returns;

import java.time.Duration;
import java.time.Instant;

/**
 * Whether a delivered order is still inside the return window stored on that order.
 * A later change to the shop window does not belong in this check.
 */
public final class ReturnWindow {
    private ReturnWindow() {
    }

    public static boolean open(Instant deliveredAt, Instant requestedAt, int returnDays) {
        if (deliveredAt == null || requestedAt == null || returnDays < 0) {
            return false;
        }
        if (requestedAt.isBefore(deliveredAt)) {
            return false;
        }
        if (returnDays == 0) {
            return false;
        }
        return !requestedAt.isAfter(deliveredAt.plus(Duration.ofDays(returnDays)));
    }
}
