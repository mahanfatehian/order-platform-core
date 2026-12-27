package com.orderprocessing.gateway.example;

import com.orderprocessing.gateway.CountryCharge;
import com.orderprocessing.gateway.GatewayAdapter;
import com.orderprocessing.gateway.GatewayCallback;
import com.orderprocessing.gateway.GatewayOutcome;
import com.orderprocessing.gateway.GatewayRedirect;
import com.orderprocessing.gateway.GatewayStart;
import com.orderprocessing.gateway.GatewayVerdict;
import com.orderprocessing.gateway.PaymentGateway;

import java.util.UUID;

/**
 * The adapter a shop copies. It does not import a ledger and it does not store a card number.
 * Replace {@link #confirm} with the company's server-side verify. Do not return succeeded from the browser fields.
 */
public final class ExampleGateway implements PaymentGateway, GatewayAdapter {
    public static final String ID = "example";

    private final ExampleChargeBook book = new ExampleChargeBook();

    @Override
    public String id() {
        return ID;
    }

    @Override
    public PaymentGateway gateway() {
        return this;
    }

    @Override
    public GatewayRedirect start(GatewayStart start) {
        if (start == null || start.intentId() == null) {
            throw new IllegalArgumentException("A charge needs an intent");
        }
        if (start.amountRials() <= 0) {
            throw new IllegalArgumentException("A charge needs a positive rial amount");
        }
        if (!"IRR".equals(start.currency())) {
            throw new IllegalArgumentException("This shop charges rials");
        }
        if (CallbackGuard.looksLikeACardField(start.returnUrl())) {
            throw new IllegalArgumentException("A return path cannot carry a card field");
        }
        String authority = "ex-" + start.intentId();
        book.freeze(start.intentId(), new Frozen(start.amountRials(), start.currency(), authority));
        String location = (start.returnUrl() == null ? "/shop" : start.returnUrl()) + "?authority=" + authority;
        return new GatewayRedirect(ID, location, authority);
    }

    @Override
    public GatewayVerdict verify(GatewayCallback callback) {
        if (callback == null || callback.intentId() == null) {
            return failed(null, 0, "");
        }
        if (book.alreadyCharged(callback.intentId())) {
            return new GatewayVerdict(GatewayOutcome.SUCCEEDED, callback.intentId(),
                    book.chargedAmount(callback.intentId()), "IRR", "replay", callback.authority());
        }
        Frozen held = book.open(callback.intentId()).orElse(null);
        if (held == null) {
            return failed(callback.intentId(), 0, callback.authority());
        }
        GatewayOutcome outcome = confirm(held, callback);
        long amount = CallbackGuard.amountToPost(held.amountRials(), callback.reportedAmountRials());
        if (outcome == GatewayOutcome.SUCCEEDED) {
            book.markCharged(callback.intentId(), amount);
            return new GatewayVerdict(GatewayOutcome.SUCCEEDED, callback.intentId(), amount, held.currency(),
                    "verified-" + held.authority(), held.authority());
        }
        return new GatewayVerdict(outcome, callback.intentId(), amount, held.currency(), "", callback.authority());
    }

    /**
     * The only method a shop replaces. The browser amount is ignored. Succeeded means the provider confirmed.
     */
    protected GatewayOutcome confirm(Frozen held, GatewayCallback callback) {
        if (callback.rawStatus() == null) {
            return GatewayOutcome.PENDING;
        }
        return switch (callback.rawStatus()) {
            case "ok" -> held.authority().equals(callback.authority())
                    ? GatewayOutcome.SUCCEEDED : GatewayOutcome.FAILED;
            case "cancelled" -> GatewayOutcome.CANCELLED;
            case "failed" -> GatewayOutcome.FAILED;
            default -> GatewayOutcome.PENDING;
        };
    }

    public boolean mayCharge(GatewayVerdict verdict) {
        if (verdict == null) {
            return false;
        }
        if (verdict.providerReference() != null && verdict.providerReference().equals("replay")) {
            return false;
        }
        return CountryCharge.mayPost(verdict.currency(), CountryCharge.RIAL_MINOR_UNIT, verdict.outcome());
    }

    private static GatewayVerdict failed(UUID intentId, long amount, String authority) {
        return new GatewayVerdict(GatewayOutcome.FAILED, intentId, amount, "IRR", "", authority);
    }

    public record Frozen(long amountRials, String currency, String authority) {
    }
}
