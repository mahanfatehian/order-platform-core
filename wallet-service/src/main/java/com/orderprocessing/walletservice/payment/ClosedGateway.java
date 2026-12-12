package com.orderprocessing.walletservice.payment;

import com.orderprocessing.gateway.GatewayCallback;
import com.orderprocessing.gateway.GatewayOutcome;
import com.orderprocessing.gateway.GatewayRedirect;
import com.orderprocessing.gateway.GatewayStart;
import com.orderprocessing.gateway.GatewayVerdict;
import com.orderprocessing.gateway.PaymentGateway;

import java.util.UUID;

/**
 * An unknown gateway id. It can start nothing and it can never succeed, so the wallet is not charged.
 */
public final class ClosedGateway implements PaymentGateway {
    private final String id;

    public ClosedGateway(String id) {
        this.id = id == null || id.isBlank() ? "closed" : id;
    }

    @Override
    public String id() {
        return id;
    }

    @Override
    public GatewayRedirect start(GatewayStart start) {
        throw new IllegalStateException("No payment gateway is registered for " + id);
    }

    @Override
    public GatewayVerdict verify(GatewayCallback callback) {
        UUID intentId = callback == null ? null : callback.intentId();
        return new GatewayVerdict(GatewayOutcome.FAILED, intentId, 0, "IRR", "", "");
    }
}
