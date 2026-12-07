package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.OrderView;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class NextStepTest {
    @Test
    void aConfirmedOrderStillNeedsAHumanPack() {
        assertThat(NextStep.first(order("CONFIRMED"))).isEqualTo("Packing is still a human command");
    }

    @Test
    void aMissingOrderDoesNotBecomeALaunch() {
        assertThat(NextStep.first(null)).contains("missing").doesNotContain("launch");
    }

    private static OrderView order(String status) {
        return new OrderView(UUID.randomUUID(), UUID.randomUUID(), status, BigDecimal.ONE, null, List.of(),
                Instant.now(), Instant.now(), false, null, null, null, null, null, "Street", null, "Tehran", null, null, null, "IR", 0, 0L);
    }
}
