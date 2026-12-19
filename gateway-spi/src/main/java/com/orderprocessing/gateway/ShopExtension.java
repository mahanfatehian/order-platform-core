package com.orderprocessing.gateway;

import java.util.List;

/**
 * What a shop customises. Everything else in this repository stays. A gateway must not write the ledger.
 */
public final class ShopExtension {
    private ShopExtension() {
    }

    public static List<String> customPoints() {
        return List.of(
                "PaymentGateway.id",
                "PaymentGateway.start",
                "PaymentGateway.verify",
                "GatewayAdapter.gateway"
        );
    }

    public static boolean mayPost(GatewayVerdict verdict) {
        if (verdict == null) {
            return false;
        }
        return CountryCharge.mayPost(verdict.currency(), CountryCharge.RIAL_MINOR_UNIT, verdict.outcome());
    }
}
