package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ShopPicturesTest {
    @Test
    void aMissingPictureDoesNotInventAUrl() {
        assertThat(ShopPictures.src(UUID.randomUUID(), null)).isEmpty();
        assertThat(ShopPictures.src(null, UUID.randomUUID())).isEmpty();
    }

    @Test
    void aStoredPictureIsServedByTheShop() {
        UUID product = UUID.fromString("11111111-1111-1111-1111-111111111111");
        UUID picture = UUID.fromString("22222222-2222-2222-2222-222222222222");
        assertThat(ShopPictures.src(product, picture))
                .isEqualTo("/shop/products/11111111-1111-1111-1111-111111111111/pictures/22222222-2222-2222-2222-222222222222");
    }
}
