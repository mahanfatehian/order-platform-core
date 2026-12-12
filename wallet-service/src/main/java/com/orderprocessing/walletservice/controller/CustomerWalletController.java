package com.orderprocessing.walletservice.controller;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.orderprocessing.gateway.GatewayCallback;
import com.orderprocessing.walletservice.model.LedgerEntry;
import com.orderprocessing.walletservice.model.Wallet;
import com.orderprocessing.walletservice.payment.GatewayCharge;
import com.orderprocessing.walletservice.payment.PaymentIntent;
import com.orderprocessing.walletservice.payment.PaymentIntentRepository;
import com.orderprocessing.walletservice.payment.TopupService;
import com.orderprocessing.walletservice.repository.WalletRepository;
import com.orderprocessing.walletservice.service.WalletLedger;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/wallets/me")
public class CustomerWalletController {
    private final WalletLedger ledger;
    private final TopupService topups;
    private final GatewayCharge charges;
    private final PaymentIntentRepository intents;
    private final WalletRepository wallets;

    public CustomerWalletController(WalletLedger ledger, TopupService topups, GatewayCharge charges,
                                    PaymentIntentRepository intents, WalletRepository wallets) {
        this.ledger = ledger;
        this.topups = topups;
        this.charges = charges;
        this.intents = intents;
        this.wallets = wallets;
    }

    @GetMapping("/balance")
    public WalletLedger.Balance balance(@AuthenticationPrincipal Jwt jwt) {
        return ledger.balance(userId(jwt));
    }

    @GetMapping("/entries")
    public List<EntryView> entries(@AuthenticationPrincipal Jwt jwt) {
        return ledger.entries(userId(jwt)).stream().map(EntryView::from).toList();
    }

    @PostMapping("/topups")
    public TopupService.TopupStart startTopup(@AuthenticationPrincipal Jwt jwt, @RequestBody TopupRequest request) {
        return topups.start(userId(jwt), request.amountRials(), request.idempotencyKey());
    }

    @PostMapping("/topups/callback")
    public GatewayCharge.ChargeResult completeTopup(@AuthenticationPrincipal Jwt jwt,
                                                     @RequestBody CallbackRequest request) {
        UUID owner = userId(jwt);
        PaymentIntent intent = intents.findById(request.intentId())
                .orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("No such top-up"));
        Wallet wallet = wallets.findById(intent.getWalletId())
                .orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("No such top-up"));
        if (!owner.equals(wallet.getUserId())) {
            throw new org.springframework.security.access.AccessDeniedException("No such top-up");
        }
        return charges.complete(new GatewayCallback(
                request.intentId(), request.authority(), request.rawStatus(), request.reportedAmountRials()));
    }

    @GetMapping("/holds")
    public List<HoldView> holds(@AuthenticationPrincipal Jwt jwt) {
        return ledger.openHoldsFor(userId(jwt)).stream().map(HoldView::from).toList();
    }

    private UUID userId(Jwt jwt) {
        String claim = jwt == null ? null : jwt.getClaimAsString("userId");
        if (claim == null || claim.isBlank()) {
            throw new org.springframework.security.access.AccessDeniedException("The token has no wallet owner");
        }
        return UUID.fromString(claim);
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record HoldView(UUID id, long amount, String currency, UUID orderId, Instant createdAt) {
        static HoldView from(WalletLedger.OpenHold hold) {
            return new HoldView(hold.id(), hold.amount(), hold.currency(), hold.orderId(), hold.createdAt());
        }
    }

    public record TopupRequest(long amountRials, String idempotencyKey) {
    }

    public record CallbackRequest(UUID intentId, String authority, String rawStatus, Long reportedAmountRials) {
    }

    public record EntryView(UUID id, String type, long amount, String currency, String reason, String actorRole, Instant createdAt) {
        static EntryView from(LedgerEntry entry) {
            return new EntryView(entry.getId(), entry.getEntryType().name(), entry.getAmount(), entry.getCurrency(),
                    entry.getReason(), entry.getActorRole(), entry.getCreatedAt());
        }
    }
}
