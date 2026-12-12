package com.orderprocessing.walletservice.payment;

import com.orderprocessing.gateway.PaymentGateway;

/**
 * Picks the adapter by id. An unknown id cannot succeed, and the ledger is not edited to add one.
 */
public final class GatewaySelector {
    private GatewaySelector() {
    }

    public static PaymentGateway select(String id, PaymentGateway... adapters) {
        if (id != null && adapters != null) {
            for (PaymentGateway adapter : adapters) {
                if (adapter != null && id.equals(adapter.id())) {
                    return adapter;
                }
            }
        }
        return new ClosedGateway(id);
    }
}
