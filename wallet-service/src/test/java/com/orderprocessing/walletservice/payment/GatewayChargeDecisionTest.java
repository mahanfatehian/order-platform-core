package com.orderprocessing.walletservice.payment;

import com.orderprocessing.gateway.GatewayOutcome;
import com.orderprocessing.gateway.GatewayVerdict;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GatewayChargeDecisionTest {
    @Test
    void aSucceededMatchingVerdictPostsOnceAndAReplayDoesNotPostAgain() {
        UUID intentId = UUID.randomUUID();
        GatewayChargeDecision.IntentView created = new GatewayChargeDecision.IntentView(
                intentId, 1000, "IRR", PaymentIntentStatus.CREATED, null);
        GatewayVerdict verdict = new GatewayVerdict(
                GatewayOutcome.SUCCEEDED, intentId, 1000, "IRR", "iran-sandbox:auth", "auth");

        assertThat(GatewayChargeDecision.decide(created, verdict).action())
                .isEqualTo(GatewayChargeDecision.Action.POST);

        GatewayChargeDecision.IntentView verified = new GatewayChargeDecision.IntentView(
                intentId, 1000, "IRR", PaymentIntentStatus.VERIFIED, "iran-sandbox:auth");
        assertThat(GatewayChargeDecision.decide(verified, verdict).action())
                .isEqualTo(GatewayChargeDecision.Action.REPLAY);
    }

    @Test
    void pendingFailedCancelledAndAMismatchPostNothing() {
        UUID intentId = UUID.randomUUID();
        GatewayChargeDecision.IntentView intent = new GatewayChargeDecision.IntentView(
                intentId, 1000, "IRR", PaymentIntentStatus.CREATED, null);

        assertThat(GatewayChargeDecision.decide(intent, verdict(intentId, GatewayOutcome.PENDING, 1000)).action())
                .isEqualTo(GatewayChargeDecision.Action.REFUSE);
        assertThat(GatewayChargeDecision.decide(intent, verdict(intentId, GatewayOutcome.FAILED, 1000)).action())
                .isEqualTo(GatewayChargeDecision.Action.REFUSE);
        assertThat(GatewayChargeDecision.decide(intent, verdict(intentId, GatewayOutcome.CANCELLED, 1000)).action())
                .isEqualTo(GatewayChargeDecision.Action.REFUSE);
        assertThat(GatewayChargeDecision.decide(intent, verdict(intentId, GatewayOutcome.SUCCEEDED, 10000)).reason())
                .isEqualTo("AMOUNT_MISMATCH");
        assertThat(GatewayChargeDecision.decide(null, verdict(intentId, GatewayOutcome.SUCCEEDED, 1000)).reason())
                .isEqualTo("NO_INTENT");
        GatewayVerdict dollars = new GatewayVerdict(GatewayOutcome.SUCCEEDED, intentId, 1000, "USD", "ref", "auth");
        assertThat(GatewayChargeDecision.decide(intent, dollars).action())
                .isEqualTo(GatewayChargeDecision.Action.REFUSE);
    }

    private static GatewayVerdict verdict(UUID intentId, GatewayOutcome outcome, long amount) {
        return new GatewayVerdict(outcome, intentId, amount, "IRR", "ref", "auth");
    }
}
