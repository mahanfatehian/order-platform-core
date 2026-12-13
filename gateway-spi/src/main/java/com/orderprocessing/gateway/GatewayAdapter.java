package com.orderprocessing.gateway;

/**
 * How a company or country gateway is registered. Implementing this does not grant access to the ledger.
 */
public interface GatewayAdapter {
    PaymentGateway gateway();
}
