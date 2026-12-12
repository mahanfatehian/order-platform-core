package com.orderprocessing.walletservice.payment;

import com.orderprocessing.gateway.GatewayCallback;
import com.orderprocessing.gateway.GatewayOutcome;
import com.orderprocessing.gateway.PaymentGateway;
import com.orderprocessing.gateway.iran.IranSandboxGateway;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GatewaySelectorTest {
    @Test
    void anUnknownGatewayCannotSucceed() {
        PaymentGateway selected = GatewaySelector.select("other-country", new IranSandboxGateway());
        assertThat(selected.id()).isEqualTo("other-country");
        assertThat(selected.verify(new GatewayCallback(UUID.randomUUID(), "auth", "OK", 1000L)).outcome())
                .isEqualTo(GatewayOutcome.FAILED);
    }

    @Test
    void theIranSandboxIsSelectedByItsId() {
        IranSandboxGateway iran = new IranSandboxGateway();
        assertThat(GatewaySelector.select(IranSandboxGateway.ID, iran)).isSameAs(iran);
    }
}
