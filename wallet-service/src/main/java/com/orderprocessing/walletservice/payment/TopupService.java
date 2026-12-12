package com.orderprocessing.walletservice.payment;

import com.orderprocessing.gateway.GatewayRedirect;
import com.orderprocessing.gateway.GatewayStart;
import com.orderprocessing.gateway.PaymentGateway;
import com.orderprocessing.walletservice.exception.WalletException;
import com.orderprocessing.walletservice.service.WalletLedger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Opens a top-up. Starting does not credit. The wallet is charged only when {@link GatewayCharge} sees a success.
 */
@Service
public class TopupService {
    private final WalletLedger ledger;
    private final PaymentIntentService intents;
    private final PaymentGateway gateway;

    public TopupService(WalletLedger ledger, PaymentIntentService intents, PaymentGateway gateway) {
        this.ledger = ledger;
        this.intents = intents;
        this.gateway = gateway;
    }

    @Transactional
    public TopupStart start(UUID userId, long amountRials, String idempotencyKey) {
        UUID walletId = ledger.openWallet(userId);
        PaymentIntent intent = intents.open(PaymentIntentType.WALLET_TOPUP, walletId, null, amountRials, idempotencyKey);
        if (intent.getAmount() != amountRials) {
            throw WalletException.conflict("INTENT_AMOUNT", "This key already froze a different amount");
        }
        GatewayRedirect redirect = gateway.start(new GatewayStart(
                intent.getId(), intent.getAmount(), intent.getCurrency(), "/app/topup"));
        return new TopupStart(intent.getId(), redirect.gatewayId(), redirect.location(), redirect.authority(),
                intent.getAmount());
    }

    public record TopupStart(UUID intentId, String gatewayId, String location, String authority, long amountRials) {
    }
}
