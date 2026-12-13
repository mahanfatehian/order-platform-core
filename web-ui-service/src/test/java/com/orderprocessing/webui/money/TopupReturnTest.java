package com.orderprocessing.webui.money;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TopupReturnTest {
    @Test
    void aReturnCompletesOnlyWhenTheShopFrozeThatIntent() {
        UUID intentId = UUID.randomUUID();
        TopupReturn.Pending pending = new TopupReturn.Pending(intentId, 1500, "/app/checkout", true);

        assertThat(TopupReturn.canComplete(pending, intentId, "auth-1")).isTrue();
        assertThat(TopupReturn.canComplete(pending, UUID.randomUUID(), "auth-1")).isFalse();
        assertThat(TopupReturn.canComplete(pending, intentId, " ")).isFalse();
        assertThat(TopupReturn.canComplete(null, intentId, "auth-1")).isFalse();
    }

    @Test
    void theNextPageStaysInsideTheShop() {
        assertThat(TopupReturn.safeNext("/app/checkout")).isEqualTo("/app/checkout");
        assertThat(TopupReturn.safeNext("https://example.test")).isEqualTo("/app");
        assertThat(TopupReturn.safeNext("//example.test")).isEqualTo("/app");
    }
}
