package com.orderprocessing.webui.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record PublicProductView(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        String category,
        UUID categoryId,
        UUID pictureId,
        int availableQuantity
) {
    public boolean inStock() {
        return availableQuantity > 0;
    }
}
