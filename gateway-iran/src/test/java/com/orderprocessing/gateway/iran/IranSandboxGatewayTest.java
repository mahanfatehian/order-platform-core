package com.orderprocessing.gateway.iran;

import com.orderprocessing.gateway.GatewayCallback;
import com.orderprocessing.gateway.GatewayOutcome;
import com.orderprocessing.gateway.GatewayRedirect;
import com.orderprocessing.gateway.GatewayStart;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class IranSandboxGatewayTest {
    private final IranSandboxGateway gateway = new IranSandboxGateway();

    @Test
    void anOkCallbackWithTheIssuedAuthoritySucceedsAndKeepsRials() {
        UUID intentId = UUID.randomUUID();
        GatewayRedirect redirect = gateway.start(new GatewayStart(intentId, 1000, "IRR", "/app/topup"));

        var verdict = gateway.verify(new GatewayCallback(intentId, redirect.authority(), "OK", 1000L));

        assertThat(verdict.outcome()).isEqualTo(GatewayOutcome.SUCCEEDED);
        assertThat(verdict.amountRials()).isEqualTo(1000);
        assertThat(verdict.currency()).isEqualTo("IRR");
        assertThat(verdict.providerReference()).startsWith("iran-sandbox:");
    }

    @Test
    void pendingNokCancelledWrongAuthorityAndADifferentAmountDoNotSucceed() {
        UUID intentId = UUID.randomUUID();
        GatewayRedirect redirect = gateway.start(new GatewayStart(intentId, 1000, "IRR", "/app/topup"));

        assertThat(gateway.verify(new GatewayCallback(intentId, redirect.authority(), "PENDING", 1000L)).outcome())
                .isEqualTo(GatewayOutcome.PENDING);
        assertThat(gateway.verify(new GatewayCallback(intentId, redirect.authority(), "NOK", 1000L)).outcome())
                .isEqualTo(GatewayOutcome.FAILED);
        assertThat(gateway.verify(new GatewayCallback(intentId, redirect.authority(), "CANCELLED", 1000L)).outcome())
                .isEqualTo(GatewayOutcome.CANCELLED);
        assertThat(gateway.verify(new GatewayCallback(intentId, "auth-other", "OK", 1000L)).outcome())
                .isEqualTo(GatewayOutcome.FAILED);
        assertThat(gateway.verify(new GatewayCallback(intentId, redirect.authority(), "OK", 10000L)).outcome())
                .isEqualTo(GatewayOutcome.FAILED);
    }
}
