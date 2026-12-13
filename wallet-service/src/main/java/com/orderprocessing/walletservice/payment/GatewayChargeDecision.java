package com.orderprocessing.walletservice.payment;

import com.orderprocessing.gateway.CountryCharge;
import com.orderprocessing.gateway.GatewayOutcome;
import com.orderprocessing.gateway.GatewayVerdict;

import java.util.UUID;

/**
 * The money rule, with no database. A non-success never becomes a post.
 */
public final class GatewayChargeDecision {
    public enum Action {
        POST,
        REPLAY,
        REFUSE
    }

    public record IntentView(UUID id, long amount, String currency, PaymentIntentStatus status,
                             String providerReference) {
    }

    public record Result(Action action, String reason) {
        public static Result post() {
            return new Result(Action.POST, "SUCCEEDED");
        }

        public static Result replay() {
            return new Result(Action.REPLAY, "REPLAY");
        }

        public static Result refuse(String reason) {
            return new Result(Action.REFUSE, reason);
        }
    }

    private GatewayChargeDecision() {
    }

    public static Result decide(IntentView intent, GatewayVerdict verdict) {
        if (intent == null) {
            return Result.refuse("NO_INTENT");
        }
        if (verdict == null || verdict.outcome() != GatewayOutcome.SUCCEEDED) {
            return Result.refuse("NOT_SUCCEEDED");
        }
        if (intent.id() == null || !intent.id().equals(verdict.intentId())) {
            return Result.refuse("INTENT_MISMATCH");
        }
        if (intent.status() == PaymentIntentStatus.VERIFIED) {
            if (verdict.providerReference() != null && verdict.providerReference().equals(intent.providerReference())) {
                return Result.replay();
            }
            return Result.refuse("PROVIDER_REFERENCE_CONFLICT");
        }
        if (intent.status() != PaymentIntentStatus.CREATED) {
            return Result.refuse("INTENT_CLOSED");
        }
        if (verdict.amountRials() != intent.amount()
                || !CountryCharge.mayPost(verdict.currency(), CountryCharge.RIAL_MINOR_UNIT, verdict.outcome())
                || !verdict.currency().equals(intent.currency())) {
            return Result.refuse("AMOUNT_MISMATCH");
        }
        if (verdict.providerReference() == null || verdict.providerReference().isBlank()) {
            return Result.refuse("MISSING_REFERENCE");
        }
        return Result.post();
    }
}
