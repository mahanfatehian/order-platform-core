package com.orderprocessing.webui.shop;

import java.time.Duration;
import java.time.Instant;

/**
 * Whether the customer may still request a return. Uses the window copied onto the order.
 */
public final class ReturnOffer {
    private ReturnOffer() {
    }

    public static String sentence(Integer returnDays, Instant deliveredAt, Instant now) {
        int days = returnDays == null ? 30 : returnDays;
        if (days <= 0) {
            return "This order does not take a return.";
        }
        if (deliveredAt == null || now == null || now.isBefore(deliveredAt)) {
            return "A return can be requested for " + days + " days after delivery.";
        }
        if (now.isAfter(deliveredAt.plus(Duration.ofDays(days)))) {
            return "The return window stored on this order has closed.";
        }
        return "A return may still be requested. The window is " + days + " days from delivery.";
    }
}
