package com.orderprocessing.gateway.iran;

import com.orderprocessing.gateway.GatewayCallback;
import com.orderprocessing.gateway.GatewayOutcome;
import com.orderprocessing.gateway.GatewayRedirect;
import com.orderprocessing.gateway.GatewayStart;
import com.orderprocessing.gateway.GatewayVerdict;
import com.orderprocessing.gateway.PaymentGateway;

/**
 * An Iranian company gateway. It uses the same authority procedure as the sandbox.
 * A company overrides {@link #confirm} to call its own درگاه. It must not return succeeded
 * unless that provider confirmed the frozen rial amount. A blank merchant id never succeeds.
 */
public class IranCompanyGateway implements PaymentGateway {
    public static final String ID = "iran-company";

    private final String merchantId;
    private final IranSandboxGateway procedure = new IranSandboxGateway();

    public IranCompanyGateway(String merchantId) {
        this.merchantId = merchantId == null ? "" : merchantId.trim();
    }

    @Override
    public String id() {
        return ID;
    }

    public String merchantId() {
        return merchantId;
    }

    @Override
    public GatewayRedirect start(GatewayStart start) {
        if (merchantId.isBlank()) {
            throw new IllegalStateException("An Iran company gateway needs a merchant id");
        }
        return procedure.start(start);
    }

    @Override
    public GatewayVerdict verify(GatewayCallback callback) {
        if (merchantId.isBlank() || callback == null) {
            return new GatewayVerdict(GatewayOutcome.FAILED, callback == null ? null : callback.intentId(), 0, "IRR", "", "");
        }
        GatewayVerdict verdict = procedure.verify(callback);
        if (verdict.outcome() != GatewayOutcome.SUCCEEDED) {
            return verdict;
        }
        return confirm(callback, verdict);
    }

    /**
     * The company confirm call. The default accepts the sandbox verify so the owner can run without a bank.
     * A live company overrides this and returns succeeded only after its provider confirms.
     */
    protected GatewayVerdict confirm(GatewayCallback callback, GatewayVerdict verified) {
        return verified;
    }
}
