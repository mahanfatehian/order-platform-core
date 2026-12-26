package com.orderprocessing.orderservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CheckoutSheetLineRequest(
        @NotNull UUID productId,
        String name,
        long unitRials,
        @Min(0) int quantity,
        int available,
        boolean active,
        boolean pictured
) {
}
