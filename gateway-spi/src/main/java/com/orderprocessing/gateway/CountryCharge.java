package com.orderprocessing.gateway;

/**
 * Iran is the first country: rials, minor unit 1. Another country uses the same port and cannot post
 * until its own verify succeeds and the currency is still the deployment currency.
 */
public final class CountryCharge {
    public static final int RIAL_MINOR_UNIT = 1;

    private CountryCharge() {
    }

    public static boolean mayPost(String currency, int minorUnit, GatewayOutcome outcome) {
        return outcome == GatewayOutcome.SUCCEEDED && "IRR".equals(currency) && minorUnit == RIAL_MINOR_UNIT;
    }
}
