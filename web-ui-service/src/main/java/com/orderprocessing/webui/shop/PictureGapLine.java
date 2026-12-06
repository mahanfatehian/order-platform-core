package com.orderprocessing.webui.shop;

import java.util.UUID;

public record PictureGapLine(UUID productId, String name, String sku) {
    public PictureGapLine {
        if (productId == null) {
            throw new IllegalArgumentException("A picture gap needs a product");
        }
        name = name == null || name.isBlank() ? "Unnamed product" : name.trim();
        sku = sku == null || sku.isBlank() ? "-" : sku.trim();
    }
}
