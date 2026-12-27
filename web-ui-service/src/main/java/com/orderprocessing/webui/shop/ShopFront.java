package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.PublicProductView;
import com.orderprocessing.webui.dto.PublicShelfView;
import com.orderprocessing.webui.dto.ShopWindowView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The public shop groups the live shelf. It does not invent a product and it does not take payment.
 */
public final class ShopFront {
    private ShopFront() {
    }

    public static List<Shelf> shelves(PublicShelfView shelf) {
        Map<String, List<PublicProductView>> grouped = new LinkedHashMap<>();
        if (shelf == null || shelf.products() == null) {
            return List.of();
        }
        for (PublicProductView product : shelf.products()) {
            String name = product.category() == null || product.category().isBlank() ? "Shop" : product.category();
            grouped.computeIfAbsent(name, ignored -> new ArrayList<>()).add(product);
        }
        return grouped.entrySet().stream()
                .map(entry -> new Shelf(entry.getKey(), List.copyOf(entry.getValue())))
                .toList();
    }

    public static ShopWindowView windowOrDefault(ShopWindowView window) {
        if (window == null || window.displayName() == null || window.displayName().isBlank()) {
            return new ShopWindowView("Shop", "", "");
        }
        return window;
    }

    public static String buyHref() {
        return ShopReturn.buyHref("/shop");
    }

    public record Shelf(String category, List<PublicProductView> products) {
    }
}
