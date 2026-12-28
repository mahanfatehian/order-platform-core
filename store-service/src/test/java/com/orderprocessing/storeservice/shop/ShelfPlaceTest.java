package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShelfPlaceTest {
    @Test
    void aBinCodeIsNormalized() {
        assertThat(ShelfPlace.clean("  a 14 ")).isEqualTo("A-14");
        assertThat(ShelfPlace.clean("b--2")).isEqualTo("B-2");
    }

    @Test
    void aBlankCodeIsRefused() {
        assertThatThrownBy(() -> ShelfPlace.clean("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shelf place needs a code");
        assertThatThrownBy(() -> ShelfPlace.clean(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shelf place needs a code");
    }

    @Test
    void aLongCodeIsRefused() {
        assertThat(ShelfPlace.clean("A".repeat(16))).hasSize(16);
        assertThatThrownBy(() -> ShelfPlace.clean("A".repeat(17)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shelf place is at most 16 characters");
    }

    @Test
    void aPriceIsRefused() {
        assertThatThrownBy(() -> ShelfPlace.clean("rial-1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shelf place is not a price");
        assertThatThrownBy(() -> ShelfPlace.clean("price"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shelf place is not a price");
        assertThatThrownBy(() -> ShelfPlace.clean("toman"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shelf place is not a price");
    }

    @Test
    void punctuationOtherThanAHyphenIsRefused() {
        assertThatThrownBy(() -> ShelfPlace.clean("A/14"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shelf place uses letters, digits, and hyphens");
    }

    @Test
    void aPlaceDoesNotChangeStockOrNameAPrice() {
        assertThat(ShelfPlace.changesStock()).isFalse();
        assertThat(ShelfPlace.isPrice()).isFalse();
    }
}
