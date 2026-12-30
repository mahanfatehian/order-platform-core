package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProductWeightTest {
    @Test
    void gramsAreReadAsAWholeNumber() {
        assertThat(ProductWeight.clean("  800  ")).isEqualTo(800);
        assertThat(ProductWeight.clean("25000")).isEqualTo(25000);
    }

    @Test
    void aBlankZeroOrFractionIsRefused() {
        assertThatThrownBy(() -> ProductWeight.clean(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A product weight needs a number of grams");
        assertThatThrownBy(() -> ProductWeight.clean("0"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A product weight is from 1 to 25000 grams");
        assertThatThrownBy(() -> ProductWeight.clean("12.5"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A product weight is a whole number of grams");
        assertThatThrownBy(() -> ProductWeight.clean("25001"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A product weight is from 1 to 25000 grams");
    }

    @Test
    void aPriceWordIsRefused() {
        assertThatThrownBy(() -> ProductWeight.clean("1200 rials"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A product weight is not a price");
        assertThatThrownBy(() -> ProductWeight.clean("price 400"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A product weight is not a price");
    }

    @Test
    void aHiddenProductIsNotShownAndNothingIsPricedOrStocked() {
        assertThat(ProductWeight.shown(true)).isTrue();
        assertThat(ProductWeight.shown(false)).isFalse();
        assertThat(ProductWeight.changesPrice()).isFalse();
        assertThat(ProductWeight.changesStock()).isFalse();
    }
}
