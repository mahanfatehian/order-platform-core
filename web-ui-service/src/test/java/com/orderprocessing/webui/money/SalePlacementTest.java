package com.orderprocessing.webui.money;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SalePlacementTest {
    @Test
    void theOrderIsPlacedOnlyAfterASucceededCheckoutCharge() {
        assertThat(SalePlacement.placeAfterCharge(true, true, "/app/checkout")).isTrue();
        assertThat(SalePlacement.placeAfterCharge(false, true, "/app/checkout")).isFalse();
        assertThat(SalePlacement.placeAfterCharge(true, false, "/app/checkout")).isFalse();
        assertThat(SalePlacement.placeAfterCharge(true, true, "/app")).isFalse();
    }
}
