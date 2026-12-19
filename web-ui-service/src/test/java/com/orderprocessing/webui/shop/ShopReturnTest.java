package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ShopReturnTest {
    @Test
    void aShopProductPathIsASafeReturn() {
        assertThat(ShopReturn.allow("/shop/products/11111111-1111-1111-1111-111111111111"))
                .isEqualTo("/shop/products/11111111-1111-1111-1111-111111111111");
    }

    @Test
    void anOpenRedirectIsRefused() {
        assertThat(ShopReturn.allow("https://evil.example/shop")).isNull();
        assertThat(ShopReturn.allow("//evil.example/shop")).isNull();
        assertThat(ShopReturn.allow("/admin")).isNull();
        assertThat(ShopReturn.allow("/shop\\..\\admin")).isNull();
    }

    @Test
    void buyingStillStartsAtSignIn() {
        assertThat(ShopReturn.buyHref("/shop")).startsWith("/login");
        assertThat(ShopReturn.buyHref("https://evil.example")).isEqualTo("/login");
    }
}
