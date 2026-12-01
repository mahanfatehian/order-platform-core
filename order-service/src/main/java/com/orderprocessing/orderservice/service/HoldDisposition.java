package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.model.Order;

public enum HoldDisposition {
    RELEASE,
    CAPTURE,
    SKIP_PENDING;

    public static HoldDisposition of(Order order) {
        if (order == null || order.getStatus() == null) {
            return RELEASE;
        }
        return switch (order.getStatus()) {
            case PENDING -> SKIP_PENDING;
            case FAILED, CANCELLED -> RELEASE;
            case CONFIRMED, PACKAGED, SHIPPED, DELIVERED -> CAPTURE;
        };
    }

    public String inspectLabel() {
        return switch (this) {
            case RELEASE -> "RELEASE";
            case SKIP_PENDING -> "SKIP_PENDING";
            case CAPTURE -> "CAPTURE_OWED";
        };
    }
}
