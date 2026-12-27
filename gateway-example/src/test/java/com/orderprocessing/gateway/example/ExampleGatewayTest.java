package com.orderprocessing.gateway.example;

import com.orderprocessing.gateway.GatewayCallback;
import com.orderprocessing.gateway.GatewayOutcome;
import com.orderprocessing.gateway.GatewayStart;
import com.orderprocessing.gateway.GatewayVerdict;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ExampleGatewayTest {
    private final ExampleGateway gateway = new ExampleGateway();

    @Test
    void startFreezesTheRialAmountAndDoesNotNameACard() {
        UUID intent = UUID.randomUUID();
        var redirect = gateway.start(new GatewayStart(intent, 250_000L, "IRR", "/shop/return"));
        assertThat(redirect.gatewayId()).isEqualTo("example");
        assertThat(redirect.location()).doesNotContain("card");
        assertThat(redirect.authority()).startsWith("ex-");
    }

    @Test
    void aNonRialStartIsRefused() {
        assertThatThrownBy(() -> gateway.start(new GatewayStart(UUID.randomUUID(), 10L, "USD", "/shop")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aZeroAmountIsRefused() {
        assertThatThrownBy(() -> gateway.start(new GatewayStart(UUID.randomUUID(), 0L, "IRR", "/shop")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aBrowserAmountCannotForceSuccess() {
        UUID intent = UUID.randomUUID();
        var redirect = gateway.start(new GatewayStart(intent, 1000L, "IRR", "/shop"));
        GatewayVerdict verdict = gateway.verify(new GatewayCallback(intent, redirect.authority(), "failed", 9_999_999L));
        assertThat(verdict.outcome()).isEqualTo(GatewayOutcome.FAILED);
        assertThat(verdict.amountRials()).isEqualTo(1000L);
        assertThat(gateway.mayCharge(verdict)).isFalse();
    }

    @Test
    void pendingFailedAndCancelledDoNotCharge() {
        UUID intent = UUID.randomUUID();
        var redirect = gateway.start(new GatewayStart(intent, 1000L, "IRR", "/shop"));
        assertThat(gateway.verify(new GatewayCallback(intent, redirect.authority(), "pending", 1000L)).outcome())
                .isEqualTo(GatewayOutcome.PENDING);
        assertThat(gateway.verify(new GatewayCallback(intent, redirect.authority(), "cancelled", 1000L)).outcome())
                .isEqualTo(GatewayOutcome.CANCELLED);
        assertThat(gateway.verify(new GatewayCallback(intent, redirect.authority(), "failed", 1000L)).outcome())
                .isEqualTo(GatewayOutcome.FAILED);
    }

    @Test
    void aMatchingServerAuthorityCanSucceedAndStillIgnoresTheBrowserAmount() {
        UUID intent = UUID.randomUUID();
        var redirect = gateway.start(new GatewayStart(intent, 1000L, "IRR", "/shop"));
        GatewayVerdict verdict = gateway.verify(new GatewayCallback(intent, redirect.authority(), "ok", 1L));
        assertThat(verdict.outcome()).isEqualTo(GatewayOutcome.SUCCEEDED);
        assertThat(verdict.amountRials()).isEqualTo(1000L);
        assertThat(gateway.mayCharge(verdict)).isTrue();
    }

    @Test
    void aWrongAuthorityDoesNotSucceed() {
        UUID intent = UUID.randomUUID();
        gateway.start(new GatewayStart(intent, 1000L, "IRR", "/shop"));
        GatewayVerdict verdict = gateway.verify(new GatewayCallback(intent, "forged", "ok", 1000L));
        assertThat(verdict.outcome()).isEqualTo(GatewayOutcome.FAILED);
        assertThat(gateway.mayCharge(verdict)).isFalse();
    }

    @Test
    void anUnknownIntentDoesNotSucceed() {
        GatewayVerdict verdict = gateway.verify(new GatewayCallback(UUID.randomUUID(), "ex-nope", "ok", 1000L));
        assertThat(verdict.outcome()).isEqualTo(GatewayOutcome.FAILED);
        assertThat(gateway.mayCharge(verdict)).isFalse();
    }
}
