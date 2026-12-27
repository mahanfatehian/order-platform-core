package com.orderprocessing.orderservice.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CheckoutSheetResponse(
        UUID id,
        long goodsRials,
        int rateBps,
        long taxRials,
        long chargedRials,
        long shortfallRials,
        long minimumRials,
        boolean shopOpen,
        boolean mayPlace,
        List<String> problems,
        List<String> notes,
        List<CheckoutSheetLineResponse> lines,
        String text,
        Instant createdAt,
        String courierNote
) {
    public CheckoutSheetResponse(UUID id, long goodsRials, int rateBps, long taxRials, long chargedRials,
                                 long shortfallRials, long minimumRials, boolean shopOpen, boolean mayPlace,
                                 List<String> problems, List<String> notes, List<CheckoutSheetLineResponse> lines,
                                 String text, Instant createdAt) {
        this(id, goodsRials, rateBps, taxRials, chargedRials, shortfallRials, minimumRials, shopOpen, mayPlace,
                problems, notes, lines, text, createdAt, "");
    }
}
