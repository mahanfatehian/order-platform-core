package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.OrderView;

import java.util.ArrayList;
import java.util.List;

public final class FulfillmentChecklist {
    private FulfillmentChecklist() {
    }

    public static List<String> openSteps(OrderView order) {
        if (order == null || order.status() == null) {
            return List.of("The order is missing");
        }
        List<String> open = new ArrayList<>();
        switch (order.status()) {
            case "CONFIRMED" -> {
                if (blank(order.shipLine1()) || blank(order.shipCity())) {
                    open.add("A ship-to address is required before packing");
                }
                open.add("Packing is still a human command");
            }
            case "PACKAGED" -> {
                if (blank(order.trackingReference())) {
                    open.add("A tracking reference is required before shipping");
                }
                open.add("Shipping is still a human command");
            }
            case "SHIPPED" -> open.add("Delivery is still a human command");
            case "DELIVERED" -> open.add("A return can be requested once");
            case "FAILED", "CANCELLED" -> open.add("No further fulfillment command is open");
            default -> open.add("This status has no operator command on this page");
        }
        return List.copyOf(open);
    }

    private static boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
