package com.orderprocessing.webui.shop;

import java.util.UUID;

public record LowStockLine(UUID productId, String name, String sku, int available) {
    public LowStockLine {
        if (productId == null) {
            throw new IllegalArgumentException("A low-stock line needs a product");
        }
        name = name == null || name.isBlank() ? "Unnamed product" : name.trim();
        sku = sku == null || sku.isBlank() ? "-" : sku.trim();
        if (available < 0 || available > LowStockDesk.THRESHOLD) {
            throw new IllegalArgumentException("A low-stock line stays at or below the threshold");
        }
    }
}
