package com.orderprocessing.gateway.iran;

import com.orderprocessing.gateway.GatewayCallback;
import com.orderprocessing.gateway.GatewayOutcome;
import com.orderprocessing.gateway.GatewayRedirect;
import com.orderprocessing.gateway.GatewayStart;
import com.orderprocessing.gateway.GatewayVerdict;
import com.orderprocessing.gateway.PaymentGateway;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * An Iran-shaped sandbox: issue an authority, freeze the rial amount, and succeed only on a later verify.
 *
 * <p>This is the shape a company adapter follows (request, redirect, callback status, server-side verify).
 * It is not Zarinpal, Saman, or any other live درگاه. A second company implements {@link PaymentGateway}
 * with its own id and does not edit the wallet ledger.
 */
public final class IranSandboxGateway implements PaymentGateway {
    public static final String ID = "iran-sandbox";

    private final ConcurrentHashMap<String, Frozen> issued = new ConcurrentHashMap<>();

    @Override
    public String id() {
        return ID;
    }

    @Override
    public GatewayRedirect start(GatewayStart start) {
        if (start == null || start.intentId() == null) {
            throw new IllegalArgumentException("A gateway start needs an intent");
        }
        if (start.amountRials() <= 0) {
            throw new IllegalArgumentException("A gateway amount must be positive rials");
        }
        if (!"IRR".equals(start.currency())) {
            throw new IllegalArgumentException("This gateway freezes rials only");
        }
        String authority = "auth-" + UUID.randomUUID();
        issued.put(authority, new Frozen(start.intentId(), start.amountRials()));
        String location = start.returnUrl() + "?intent=" + start.intentId() + "&authority=" + authority;
        return new GatewayRedirect(ID, location, authority);
    }

    @Override
    public GatewayVerdict verify(GatewayCallback callback) {
        if (callback == null || callback.intentId() == null || callback.authority() == null) {
            return failed(callback, GatewayOutcome.FAILED);
        }
        Frozen frozen = issued.get(callback.authority());
        if (frozen == null || !frozen.intentId().equals(callback.intentId())) {
            return failed(callback, GatewayOutcome.FAILED);
        }
        GatewayOutcome outcome = outcome(callback.rawStatus());
        if (outcome != GatewayOutcome.SUCCEEDED) {
            return new GatewayVerdict(outcome, callback.intentId(), frozen.amountRials(), "IRR", "", callback.authority());
        }
        if (callback.reportedAmountRials() == null || callback.reportedAmountRials() != frozen.amountRials()) {
            return new GatewayVerdict(GatewayOutcome.FAILED, callback.intentId(), frozen.amountRials(), "IRR", "",
                    callback.authority());
        }
        return new GatewayVerdict(GatewayOutcome.SUCCEEDED, callback.intentId(), frozen.amountRials(), "IRR",
                ID + ":" + callback.authority(), callback.authority());
    }

    private static GatewayOutcome outcome(String rawStatus) {
        if ("OK".equals(rawStatus)) {
            return GatewayOutcome.SUCCEEDED;
        }
        if ("PENDING".equals(rawStatus)) {
            return GatewayOutcome.PENDING;
        }
        if ("CANCELLED".equals(rawStatus)) {
            return GatewayOutcome.CANCELLED;
        }
        return GatewayOutcome.FAILED;
    }

    private static GatewayVerdict failed(GatewayCallback callback, GatewayOutcome outcome) {
        UUID intentId = callback == null ? null : callback.intentId();
        String authority = callback == null ? "" : callback.authority();
        return new GatewayVerdict(outcome, intentId, 0, "IRR", "", authority == null ? "" : authority);
    }

    private record Frozen(UUID intentId, long amountRials) {
    }
}
