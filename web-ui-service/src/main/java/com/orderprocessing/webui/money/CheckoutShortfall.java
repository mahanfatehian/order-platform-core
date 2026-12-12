package com.orderprocessing.webui.money;

/**
 * How many rials checkout still needs. Uses the same minor units as {@link CheckoutCharge}. Does not scale them.
 */
public final class CheckoutShortfall {
    private CheckoutShortfall() {
    }

    public static long rials(long charged, Long available) {
        long have = available == null || available < 0 ? 0 : available;
        if (charged <= have) {
            return 0;
        }
        return charged - have;
    }
}
