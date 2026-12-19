package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.PublicProductView;
import com.orderprocessing.webui.dto.PublicShelfView;
import com.orderprocessing.webui.dto.ShopWindowView;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ShopFrontTest {
    @Test
    void productsAreGroupedByTheMerchantCategory() {
        PublicShelfView shelf = new PublicShelfView(
                new ShopWindowView("North lamps", "Open today", "shop@example.com"),
                List.of("Lamps", "Kitchen"),
                List.of(product("Desk lamp", "Lamps"), product("Mug", "Kitchen"), product("Floor lamp", "Lamps")),
                false);
        assertThat(ShopFront.shelves(shelf)).hasSize(2);
        assertThat(ShopFront.shelves(shelf).get(0).products()).extracting(PublicProductView::name)
                .containsExactly("Desk lamp", "Floor lamp");
    }

    @Test
    void aMissingWindowDoesNotInventABrand() {
        assertThat(ShopFront.windowOrDefault(null).displayName()).isEqualTo("Shop");
    }

    @Test
    void buyingStaysBehindSignIn() {
        assertThat(ShopFront.buyHref()).isEqualTo("/login?next=/shop");
    }

    private static PublicProductView product(String name, String category) {
        return new PublicProductView(UUID.randomUUID(), name, "", new BigDecimal("10"), category, null, null, 1);
    }
}
