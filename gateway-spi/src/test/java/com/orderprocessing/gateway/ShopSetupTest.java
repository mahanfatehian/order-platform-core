package com.orderprocessing.gateway;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ShopSetupTest {
    @Test
    void aNamedRialShopWithAWindowIsReady() {
        assertThat(ShopSetup.ready("example", "IRR", 1, "North lamps")).isTrue();
        assertThat(ShopSetup.check("example", "IRR", 1, "North lamps")).isEmpty();
    }

    @Test
    void aMissingGatewayIsNotReady() {
        assertThat(ShopSetup.ready("", "IRR", 1, "North lamps")).isFalse();
        assertThat(ShopSetup.check(null, "IRR", 1, "North lamps")).contains("gateway");
    }

    @Test
    void anotherCurrencyIsNotThisDeployment() {
        assertThat(ShopSetup.ready("example", "USD", 1, "North lamps")).isFalse();
        assertThat(ShopSetup.ready("example", "IRR", 100, "North lamps")).isFalse();
    }

    @Test
    void aBlankWindowIsNotReady() {
        assertThat(ShopSetup.ready("example", "IRR", 1, "  ")).isFalse();
    }
}
