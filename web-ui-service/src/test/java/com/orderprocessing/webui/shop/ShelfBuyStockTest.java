package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ShelfBuyStockTest {
    @Test
    void moreUnitsThanAvailableAreRefused() {
        assertThat(ShelfBuy.refusal(true, UUID.randomUUID(), 4, 1)).contains("Not enough");
    }
}
