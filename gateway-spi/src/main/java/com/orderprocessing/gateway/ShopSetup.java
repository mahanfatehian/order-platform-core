package com.orderprocessing.gateway;

/**
 * What a new shop must have before it takes a payment. This check does not move money.
 */
public final class ShopSetup {
    private ShopSetup() {
    }

    public static String check(String gatewayId, String currency, int minorUnit, String windowName) {
        if (gatewayId == null || gatewayId.isBlank()) {
            return "A shop names its gateway. The ledger is not edited.";
        }
        if (!"IRR".equals(currency) || minorUnit != CountryCharge.RIAL_MINOR_UNIT) {
            return "This deployment charges rials, minor unit 1.";
        }
        if (windowName == null || windowName.isBlank()) {
            return "The public shelf needs a shop name.";
        }
        return "";
    }

    public static boolean ready(String gatewayId, String currency, int minorUnit, String windowName) {
        return check(gatewayId, currency, minorUnit, windowName).isEmpty();
    }
}
