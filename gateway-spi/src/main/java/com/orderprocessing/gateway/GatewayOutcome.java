package com.orderprocessing.gateway;

/**
 * What a gateway procedure finished as. Only {@link #SUCCEEDED} may be offered to the wallet.
 */
public enum GatewayOutcome {
    SUCCEEDED,
    PENDING,
    FAILED,
    CANCELLED
}
