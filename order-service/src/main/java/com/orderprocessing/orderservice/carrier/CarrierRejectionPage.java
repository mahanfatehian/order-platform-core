package com.orderprocessing.orderservice.carrier;

import java.util.List;

public record CarrierRejectionPage(List<CarrierRejection> rejections, boolean truncated) {
    public static final int LIMIT = 50;

    public CarrierRejectionPage {
        rejections = rejections == null ? List.of() : List.copyOf(rejections);
        if (rejections.size() > LIMIT) {
            throw new IllegalArgumentException("A carrier rejection page cannot hold more than " + LIMIT + " rows");
        }
    }

    public int size() {
        return rejections.size();
    }
}
