package com.orderprocessing.walletservice.payment;

import com.orderprocessing.gateway.GatewayCallback;
import com.orderprocessing.gateway.GatewayOutcome;
import com.orderprocessing.gateway.GatewayVerdict;
import com.orderprocessing.gateway.PaymentGateway;
import com.orderprocessing.walletservice.model.LedgerEntry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Turns a gateway verdict into a ledger post. Pending, failed, cancelled, and a mismatch post nothing.
 */
@Service
public class GatewayCharge {
    private final PaymentIntentRepository intents;
    private final PaymentAttemptRepository attempts;
    private final PaymentGateway gateway;
    private final WalletPaymentApplier applier;

    public GatewayCharge(PaymentIntentRepository intents, PaymentAttemptRepository attempts, PaymentGateway gateway,
                         WalletPaymentApplier applier) {
        this.intents = intents;
        this.attempts = attempts;
        this.gateway = gateway;
        this.applier = applier;
    }

    @Transactional
    public ChargeResult complete(GatewayCallback callback) {
        if (callback == null || callback.intentId() == null) {
            return ChargeResult.notCharged("NO_INTENT", GatewayOutcome.FAILED);
        }
        PaymentIntent intent = intents.findById(callback.intentId()).orElse(null);
        if (intent == null) {
            return ChargeResult.notCharged("NO_INTENT", GatewayOutcome.FAILED);
        }
        GatewayVerdict verdict = gateway.verify(callback);
        record(intent, callback, verdict);
        GatewayChargeDecision.Result decision = GatewayChargeDecision.decide(view(intent), verdict);
        if (decision.action() == GatewayChargeDecision.Action.REPLAY) {
            return new ChargeResult(true, "REPLAY", GatewayOutcome.SUCCEEDED, intent.getLedgerEntryId());
        }
        if (decision.action() != GatewayChargeDecision.Action.POST) {
            return new ChargeResult(false, decision.reason(), verdict.outcome(), null);
        }
        LedgerEntry entry = applier.apply(new VerifiedPayment(
                intent.getId(), intent.getAmount(), intent.getCurrency(), verdict.providerReference()));
        if (entry == null) {
            return ChargeResult.notCharged("NOT_POSTED", verdict.outcome());
        }
        return new ChargeResult(true, "SUCCEEDED", GatewayOutcome.SUCCEEDED, entry.getId());
    }

    private void record(PaymentIntent intent, GatewayCallback callback, GatewayVerdict verdict) {
        PaymentAttempt attempt = new PaymentAttempt();
        attempt.setId(UUID.randomUUID());
        attempt.setIntentId(intent.getId());
        attempt.setOutcome(verdict.outcome().name());
        attempt.setAuthority(callback.authority());
        attempt.setReportedAmount(callback.reportedAmountRials());
        attempt.setCreatedAt(Instant.now());
        attempts.save(attempt);
    }

    private static GatewayChargeDecision.IntentView view(PaymentIntent intent) {
        return new GatewayChargeDecision.IntentView(intent.getId(), intent.getAmount(), intent.getCurrency(),
                intent.getStatus(), intent.getProviderReference());
    }

    public record ChargeResult(boolean charged, String reason, GatewayOutcome outcome, UUID ledgerEntryId) {
        public static ChargeResult notCharged(String reason, GatewayOutcome outcome) {
            return new ChargeResult(false, reason, outcome, null);
        }
    }
}
