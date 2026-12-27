package com.orderprocessing.gateway;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ShopExtensionTest {
    @Test
    void aShopCustomisesTheGatewayAndNotTheLedger() {
        assertThat(ShopExtension.customPoints())
                .contains("PaymentGateway.verify")
                .doesNotContain("WalletLedger");
    }

    @Test
    void onlyASucceededRialVerdictMayPost() {
        GatewayVerdict succeeded = new GatewayVerdict(
                GatewayOutcome.SUCCEEDED, UUID.randomUUID(), 1000L, "IRR", "ref", "auth");
        GatewayVerdict pending = new GatewayVerdict(
                GatewayOutcome.PENDING, UUID.randomUUID(), 1000L, "IRR", "", "auth");
        GatewayVerdict otherCurrency = new GatewayVerdict(
                GatewayOutcome.SUCCEEDED, UUID.randomUUID(), 1000L, "USD", "ref", "auth");
        assertThat(ShopExtension.mayPost(succeeded)).isTrue();
        assertThat(ShopExtension.mayPost(pending)).isFalse();
        assertThat(ShopExtension.mayPost(otherCurrency)).isFalse();
        assertThat(ShopExtension.mayPost(null)).isFalse();
    }
}
