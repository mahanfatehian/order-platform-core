package com.orderprocessing.gateway;

import java.util.UUID;

/**
 * The adapter's own result. {@code amountRials} is the amount the adapter froze, not a number copied from the browser.
 */
public record GatewayVerdict(
        GatewayOutcome outcome,
        UUID intentId,
        long amountRials,
        String currency,
        String providerReference,
        String authority) {
}
