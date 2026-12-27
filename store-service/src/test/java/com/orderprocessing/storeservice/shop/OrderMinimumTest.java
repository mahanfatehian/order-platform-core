package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderMinimumTest {
    @Test
    void aMissingMinimumIsOff() {
        assertThat(OrderMinimum.clean(null)).isZero();
        assertThat(OrderMinimum.below(100, 0)).isFalse();
    }

    @Test
    void goodsUnderTheFloorAreBelow() {
        assertThat(OrderMinimum.below(999, 1000)).isTrue();
        assertThat(OrderMinimum.below(1000, 1000)).isFalse();
    }

    @Test
    void aNegativeMinimumIsRefused() {
        assertThatThrownBy(() -> OrderMinimum.clean(-1L)).isInstanceOf(IllegalArgumentException.class);
    }
}
