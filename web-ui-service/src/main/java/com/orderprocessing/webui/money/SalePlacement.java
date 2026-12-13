package com.orderprocessing.webui.money;

/**
 * The order is placed only after the gateway charge succeeded and checkout asked for that.
 */
public final class SalePlacement {
    private SalePlacement() {
    }

    public static boolean placeAfterCharge(boolean charged, boolean placeOrder, String next) {
        return charged && placeOrder && "/app/checkout".equals(next);
    }
}
