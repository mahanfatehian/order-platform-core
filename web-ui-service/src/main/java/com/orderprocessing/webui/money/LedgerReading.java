package com.orderprocessing.webui.money;

import com.orderprocessing.webui.shop.RialPrice;

/**
 * How a customer reads one wallet row. Reading does not post, release, or refund.
 */
public final class LedgerReading {
    private LedgerReading() {
    }

    public record Line(String type, String sentence, String amount) {
    }

    public static Line of(String type, long amount) {
        String shown = RialPrice.format(amount);
        String kind = type == null ? "" : type.trim().toUpperCase();
        String sentence = switch (kind) {
            case "CREDIT" -> "Credited. This page did not add it.";
            case "HOLD" -> "Held for an order. Not spent.";
            case "CAPTURE" -> "Captured from a hold. The balance is not edited here.";
            case "RELEASE" -> "Hold released. Not a new credit.";
            case "REFUND" -> "Refunded once. Not a second refund.";
            default -> "Recorded. This page does not change the balance.";
        };
        return new Line(kind.isEmpty() ? "RECORDED" : kind, sentence, shown);
    }
}
