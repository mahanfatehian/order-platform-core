package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OrderFloorTest {
    @Test
    void zeroMeansNoMinimum() {
        assertThat(OrderFloor.below(10, 0)).isFalse();
        assertThat(OrderFloor.sentence(0)).isEqualTo("No minimum order.");
    }

    @Test
    void aShortCartIsNamedAndNotCharged() {
        assertThat(OrderFloor.below(500, 1000)).isTrue();
        assertThat(OrderFloor.sentence(1000)).contains("1000 rials");
    }
}
