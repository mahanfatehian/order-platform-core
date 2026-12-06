package com.orderprocessing.webui.shop;

import java.util.UUID;

public record ShipAddressGapLine(UUID orderId, String status) {
    public ShipAddressGapLine {
        if (orderId == null || status == null || status.isBlank()) {
            throw new IllegalArgumentException("A ship-address gap needs an order and a status");
        }
    }
}
