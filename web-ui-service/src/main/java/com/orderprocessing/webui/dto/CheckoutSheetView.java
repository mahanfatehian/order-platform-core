package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CheckoutSheetView(
        UUID id,
        long goodsRials,
        int rateBps,
        long taxRials,
        long chargedRials,
        long shortfallRials,
        boolean mayPlace,
        List<String> problems,
        String text,
        Instant createdAt,
        String courierNote
) {
    public CheckoutSheetView {
        courierNote = courierNote == null ? "" : courierNote;
    }
}
