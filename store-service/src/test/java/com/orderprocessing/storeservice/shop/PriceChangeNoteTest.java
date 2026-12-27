package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PriceChangeNoteTest {
    @Test
    void aDifferentPriceIsAChange() {
        assertThat(PriceChangeNote.changed(new BigDecimal("29.90"), new BigDecimal("39.90"))).isTrue();
    }

    @Test
    void equalPricesWithDifferentScaleAreNotAChange() {
        assertThat(PriceChangeNote.changed(new BigDecimal("120000.00"), new BigDecimal("120000"))).isFalse();
    }

    @Test
    void aMissingNextPriceIsNotAChange() {
        assertThat(PriceChangeNote.changed(new BigDecimal("120000.00"), null)).isFalse();
    }

    @Test
    void aPriceChangeDoesNotAffectStock() {
        assertThat(PriceChangeNote.affectsStock()).isFalse();
    }
}
