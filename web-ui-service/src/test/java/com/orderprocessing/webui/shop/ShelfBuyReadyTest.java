package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ShelfBuyReadyTest {
    @Test
    void anActivePicturedProductWithStockCanBeAdded() {
        assertThat(ShelfBuy.refusal(true, UUID.randomUUID(), 2, 5)).isNull();
    }
}
