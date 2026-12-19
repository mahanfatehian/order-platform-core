package com.orderprocessing.gateway.example;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CallbackGuardTest {
    @Test
    void aCardFieldIsRefused() {
        assertThat(CallbackGuard.looksLikeACardField("cardNumber")).isTrue();
        assertThat(CallbackGuard.looksLikeACardField("cvv")).isTrue();
        assertThat(CallbackGuard.looksLikeACardField("authority")).isFalse();
    }

    @Test
    void thePostedAmountIsTheFrozenAmount() {
        assertThat(CallbackGuard.amountToPost(1000L, 1L)).isEqualTo(1000L);
        assertThat(CallbackGuard.amountToPost(1000L, null)).isEqualTo(1000L);
    }
}
