package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class RialPriceTest {
    @Test
    void aCatalogPriceStaysInRials() {
        assertThat(RialPrice.format(new BigDecimal("120000"))).isEqualTo("120,000 rials");
    }

    @Test
    void aMissingPriceIsNotInventedAsASale() {
        assertThat(RialPrice.format(null)).isEqualTo("0 rials");
    }

    @Test
    void aMinorAmountIsStillRials() {
        assertThat(RialPrice.format(22000L)).isEqualTo("22,000 rials");
    }
}
