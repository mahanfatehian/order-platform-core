package com.orderprocessing.orderservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CheckoutSheetRequest(
        @NotNull @Valid List<CheckoutSheetLineRequest> lines,
        int rateBps,
        Long availableRials,
        boolean shopOpen,
        long minimumRials,
        int maxUnits,
        long browserRials,
        String courierNote
) {
    public CheckoutSheetRequest {
        courierNote = courierNote == null ? "" : courierNote;
    }

    public CheckoutSheetRequest(List<CheckoutSheetLineRequest> lines, int rateBps, Long availableRials,
                                boolean shopOpen, long minimumRials, int maxUnits, long browserRials) {
        this(lines, rateBps, availableRials, shopOpen, minimumRials, maxUnits, browserRials, "");
    }
}
