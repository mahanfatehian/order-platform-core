package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ShelfBuyInactiveTest {
    @Test
    void anInactiveProductCannotBeBought() {
        assertThat(ShelfBuy.refusal(false, UUID.randomUUID(), 1, 5)).contains("not for sale");
    }
}
