package com.orderprocessing.storeservice.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PublicProductResponse(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        String category,
        UUID categoryId,
        UUID pictureId,
        int availableQuantity
) {
}
