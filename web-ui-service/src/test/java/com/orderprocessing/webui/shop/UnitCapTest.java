package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UnitCapTest {
    @Test
    void aMissingCapDoesNotRefuse() {
        assertThat(UnitCap.over(20, 0)).isFalse();
    }

    @Test
    void sixUnitsOfAFiveCapIsOver() {
        assertThat(UnitCap.over(6, 5)).isTrue();
    }
}
