package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.OrderItemView;
import com.orderprocessing.webui.dto.ProductView;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Which lines of a past order can go back into the cart. Nothing is charged.
 */
public final class BuyAgain {
    private BuyAgain() {
    }

    public record Pick(UUID productId, int quantity, String skipped) {
        public boolean added() {
            return productId != null && quantity > 0 && skipped == null;
        }
    }

    public static List<Pick> picks(List<OrderItemView> items, List<ProductView> products, int cap) {
        List<Pick> picks = new ArrayList<>();
        if (items == null) {
            return List.of();
        }
        for (OrderItemView item : items) {
            ProductView product = find(products, item.productId());
            if (product == null) {
                picks.add(new Pick(item.productId(), 0, item.productName() + " is no longer on the shelf."));
                continue;
            }
            int quantity = capped(item.quantity(), product.availableQuantity(), cap);
            String refusal = ShelfBuy.refusal(product.active(), product.pictureId(), quantity, product.availableQuantity());
            if (refusal != null) {
                picks.add(new Pick(product.id(), 0, product.name() + ": " + refusal));
            } else {
                picks.add(new Pick(product.id(), quantity, null));
            }
        }
        return List.copyOf(picks);
    }

    private static int capped(int ordered, int available, int cap) {
        int quantity = Math.min(ordered, available);
        if (cap > 0) {
            quantity = Math.min(quantity, cap);
        }
        return quantity;
    }

    private static ProductView find(List<ProductView> products, UUID id) {
        if (products == null || id == null) {
            return null;
        }
        for (ProductView product : products) {
            if (id.equals(product.id())) {
                return product;
            }
        }
        return null;
    }

    public static ProductView sample(UUID id, boolean active, UUID pictureId, int available) {
        return new ProductView(id, "Lamp", "", "SKU", BigDecimal.ONE, "Lamps", active, available,
                null, null, null, pictureId);
    }
}
