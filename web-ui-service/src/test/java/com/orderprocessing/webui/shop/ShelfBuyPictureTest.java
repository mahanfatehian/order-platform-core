package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ShelfBuyPictureTest {
    @Test
    void aProductWithoutAPictureCannotBeBought() {
        assertThat(ShelfBuy.refusal(true, null, 1, 5)).contains("no picture");
    }
}
