package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReorderPointTest {
    @Test
    void aWholeNumberOfUnitsIsKept() {
        assertThat(ReorderPoint.clean("  8  ")).isEqualTo(8);
        assertThat(ReorderPoint.clean("30")).isEqualTo(30);
    }

    @Test
    void zeroAFractionAndAPriceAreRefused() {
        assertThatThrownBy(() -> ReorderPoint.clean("0"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A reorder point is from 1 to 30 units");
        assertThatThrownBy(() -> ReorderPoint.clean("4.5"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A reorder point is a whole number of units");
        assertThatThrownBy(() -> ReorderPoint.clean("8 toman"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A reorder point is not a price");
        assertThatThrownBy(() -> ReorderPoint.clean(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A reorder point needs a number of units");
    }

    @Test
    void shortMeansAvailableIsAtOrBelowThePoint() {
        assertThat(ReorderPoint.shortOf(5, 5)).isTrue();
        assertThat(ReorderPoint.shortOf(4, 5)).isTrue();
        assertThat(ReorderPoint.shortOf(6, 5)).isFalse();
    }

    @Test
    void aPointDoesNotChangeQuantity() {
        assertThat(ReorderPoint.changesQuantity()).isFalse();
    }
}
