package com.orderprocessing.storeservice.shop;

/**
 * The return sentence a customer can read before paying. It does not refund.
 */
public final class ReturnPromise {
    private ReturnPromise() {
    }

    public static String text(int days) {
        int clean = ReturnDays.clean(days);
        if (clean == 0) {
            return "This shop does not take a return.";
        }
        if (clean == 1) {
            return "A return may be requested for 1 day after delivery.";
        }
        return "A return may be requested for " + clean + " days after delivery.";
    }
}
