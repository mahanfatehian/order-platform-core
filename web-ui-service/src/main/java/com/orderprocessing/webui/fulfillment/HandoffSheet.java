package com.orderprocessing.webui.fulfillment;

import com.orderprocessing.webui.dto.OrderView;

import java.util.UUID;

public record HandoffSheet(UUID orderId, ShipSnapshot shipTo, String trackingReference) {
    public static HandoffSheet from(OrderView order) {
        if (order == null || order.id() == null) {
            throw new IllegalArgumentException("A handoff sheet needs an order");
        }
        return new HandoffSheet(order.id(), ShipSnapshot.from(order), order.trackingReference());
    }

    public boolean hasTracking() {
        return trackingReference != null && !trackingReference.isBlank();
    }
}
