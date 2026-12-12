package com.orderprocessing.gateway;

import java.util.UUID;

/**
 * Untrusted fields from a browser return. The reported amount must not be posted until the adapter verifies it.
 */
public record GatewayCallback(UUID intentId, String authority, String rawStatus, Long reportedAmountRials) {
}
