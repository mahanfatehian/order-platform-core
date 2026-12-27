package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.OrderItemView;
import com.orderprocessing.webui.dto.OrderView;

import java.util.ArrayList;
import java.util.List;

/**
 * The text a customer can read for one order. Building it does not change the order or the wallet.
 */
public final class CustomerReceipt {
    private CustomerReceipt() {
    }

    public static String of(OrderView order) {
        List<String> lines = new ArrayList<>();
        lines.add("Receipt");
        lines.add("This receipt does not change the order and does not move the wallet.");
        lines.add("Status: " + status(order.status()));
        if (order.failureReason() != null && !order.failureReason().isBlank()) {
            lines.add("Failure: " + order.failureReason().trim());
        }
        lines.add("Lines");
        if (order.items().isEmpty()) {
            lines.add("No lines.");
        }
        long goods = 0L;
        for (OrderItemView item : order.items()) {
            long line = item.effectiveLineTotal().longValue();
            goods += line;
            lines.add(item.productName() + " × " + item.quantity() + " — " + RialPrice.format(line));
        }
        lines.add("Goods " + RialPrice.format(goods));
        long tax = order.taxAmountMinor() == null ? 0L : order.taxAmountMinor();
        int rate = order.taxRateBps() == null ? 0 : order.taxRateBps();
        lines.add("Tax " + rate + " bps " + RialPrice.format(tax));
        long charged = order.totalAmount() == null ? goods + tax : order.totalAmount().longValue();
        lines.add("Charged " + RialPrice.format(charged));
        if (goods + tax != charged) {
            lines.add("Goods plus tax does not equal the charged amount. This receipt does not repair it.");
        }
        lines.add(wallet(order));
        lines.add(ship(order));
        lines.add(returns(order));
        if (order.trackingReference() != null && !order.trackingReference().isBlank()) {
            lines.add("Tracking " + order.trackingReference().trim() + ". A tracking line does not mark the order delivered.");
        }
        if (order.courierNote() != null && !order.courierNote().isBlank()) {
            lines.add("Courier note: " + order.courierNote().trim() + ". This receipt does not change the order.");
        }
        lines.add("Prices are rials. There is no guest checkout.");
        return String.join("\n", lines);
    }

    public static String status(String status) {
        return switch (status == null ? "" : status) {
            case "PENDING" -> "Pending. The wallet hold is not a capture.";
            case "CONFIRMED" -> "Confirmed. Not packaged, and not shipped.";
            case "PACKAGED" -> "Packaged. Not shipped until a tracking reference is stored.";
            case "SHIPPED" -> "Shipped. Not delivered until delivery is recorded.";
            case "DELIVERED" -> "Delivered. The return window is the one copied onto this order.";
            case "CANCELLED" -> "Cancelled. A cancelled order is not charged again.";
            case "FAILED" -> "Failed. A failed order is not retried from this receipt.";
            default -> "Recorded. This receipt does not invent a status.";
        };
    }

    private static String wallet(OrderView order) {
        if (order.walletAmountMinor() == null) {
            return "No wallet amount is stored on this order.";
        }
        String amount = RialPrice.format(order.walletAmountMinor());
        if (order.held()) {
            return "Wallet " + amount + " held. Not spent.";
        }
        if (order.captured()) {
            return "Wallet " + amount + " captured. This receipt does not capture it again.";
        }
        return "Wallet " + amount + " recorded. This receipt does not post it.";
    }

    private static String ship(OrderView order) {
        if (order.shipCountry() == null || order.shipLine1() == null || order.shipCity() == null) {
            return "Ship-to is incomplete. This receipt does not invent an address.";
        }
        if (!"IR".equals(order.shipCountry())) {
            return "Ship-to is not in IR. This receipt does not ship it.";
        }
        return "Ship-to " + order.shipRecipient() + ", " + order.shipLine1() + ", " + order.shipCity() + ", IR.";
    }

    private static String returns(OrderView order) {
        if (order.returnDaysSnapshot() == null) {
            return "No return window was copied onto this order.";
        }
        if (!order.delivered()) {
            return "Return window " + order.returnDaysSnapshot() + " days, copied at checkout. It starts when delivery is recorded.";
        }
        return "Return window " + order.returnDaysSnapshot() + " days from delivery. A closed window is not refunded from this receipt.";
    }
}
