package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PriceChangeNoteTest {
    @Test
    void aPriceIsFormattedInRialsWithoutADollarSign() {
        String formatted = RialPrice.format(new BigDecimal("120000.00"));

        assertThat(formatted).contains("rials");
        assertThat(formatted).doesNotContain("$");
    }
}
