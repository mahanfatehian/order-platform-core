package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LineCapTest {
    @Test
    void aMissingCapIsOff() {
        assertThat(LineCap.clean(null)).isZero();
        assertThat(LineCap.over(40, 0)).isFalse();
    }

    @Test
    void oneUnitOverTheCapIsRefused() {
        assertThat(LineCap.over(6, 5)).isTrue();
        assertThat(LineCap.over(5, 5)).isFalse();
    }

    @Test
    void aCapAboveOneHundredIsRefused() {
        assertThatThrownBy(() -> LineCap.clean(101)).isInstanceOf(IllegalArgumentException.class);
    }
}
