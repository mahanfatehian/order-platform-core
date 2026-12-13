package com.orderprocessing.gateway.iran;

import com.orderprocessing.gateway.GatewayCallback;
import com.orderprocessing.gateway.GatewayOutcome;
import com.orderprocessing.gateway.GatewayStart;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class IranCompanyGatewayTest {
    @Test
    void aBlankMerchantIdNeverSucceeds() {
        IranCompanyGateway gateway = new IranCompanyGateway(" ");
        UUID intentId = UUID.randomUUID();
        assertThatThrownBy(() -> gateway.start(new GatewayStart(intentId, 1000, "IRR", "/app/topup")))
                .isInstanceOf(IllegalStateException.class);
        assertThat(gateway.verify(new GatewayCallback(intentId, "auth", "OK", 1000L)).outcome())
                .isEqualTo(GatewayOutcome.FAILED);
    }

    @Test
    void aNamedMerchantSucceedsOnlyOnTheIranOkProcedure() {
        IranCompanyGateway gateway = new IranCompanyGateway("merchant-1");
        UUID intentId = UUID.randomUUID();
        var redirect = gateway.start(new GatewayStart(intentId, 1000, "IRR", "/app/topup"));

        assertThat(gateway.verify(new GatewayCallback(intentId, redirect.authority(), "OK", 1000L)).outcome())
                .isEqualTo(GatewayOutcome.SUCCEEDED);
        assertThat(gateway.verify(new GatewayCallback(intentId, redirect.authority(), "NOK", 1000L)).outcome())
                .isEqualTo(GatewayOutcome.FAILED);
    }
}
