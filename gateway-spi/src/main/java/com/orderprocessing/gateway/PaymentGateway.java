package com.orderprocessing.gateway;

/**
 * A company or country payment gateway (درگاه پرداخت).
 *
 * <p>Implement this in a new module. Register it by {@link #id()}. Do not import a ledger repository,
 * and do not update a balance. The wallet posts money only after {@link GatewayOutcome#SUCCEEDED}.
 * Amounts are rials (IRR, minor unit 1). A toman scale is not this port.
 */
public interface PaymentGateway {
    String id();

    GatewayRedirect start(GatewayStart start);

    GatewayVerdict verify(GatewayCallback callback);
}
