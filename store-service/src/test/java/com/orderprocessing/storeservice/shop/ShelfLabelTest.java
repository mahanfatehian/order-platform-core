package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShelfLabelTest {
    @Test
    void aShortLabelIsKept() {
        assertThat(ShelfLabel.clean("  Blue  jar  ")).isEqualTo("Blue jar");
    }

    @Test
    void aPriceACardAndALongLabelAreRefused() {
        assertThatThrownBy(() -> ShelfLabel.clean(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shelf label needs text");
        assertThatThrownBy(() -> ShelfLabel.clean("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shelf label needs text");
        assertThatThrownBy(() -> ShelfLabel.clean("jar price"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shelf label is not a price");
        assertThatThrownBy(() -> ShelfLabel.clean("4111111111111111"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shelf label cannot store a card number");
        assertThatThrownBy(() -> ShelfLabel.clean("x".repeat(33)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shelf label is at most 32 characters");
    }

    @Test
    void aHiddenProductIsNotShown() {
        assertThat(ShelfLabel.shown(true)).isTrue();
        assertThat(ShelfLabel.shown(false)).isFalse();
    }

    @Test
    void aLabelDoesNotChangePriceOrStock() {
        assertThat(ShelfLabel.changesPrice()).isFalse();
        assertThat(ShelfLabel.changesStock()).isFalse();
    }
}
