package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.OrderView;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class FulfillmentChecklistTest {
    @Test
    void aConfirmedOrderWithoutAnAddressNamesTheGapAndDoesNotPack() {
        List<String> steps = FulfillmentChecklist.openSteps(order("CONFIRMED", null, null));

        assertThat(steps).contains("A ship-to address is required before packing");
        assertThat(steps).contains("Packing is still a human command");
    }

    @Test
    void aPackagedOrderWithoutTrackingNamesTheGap() {
        assertThat(FulfillmentChecklist.openSteps(order("PACKAGED", "1 Main", null)))
                .contains("A tracking reference is required before shipping");
    }

    @Test
    void aDeliveredOrderDoesNotOfferASecondShip() {
        assertThat(FulfillmentChecklist.openSteps(order("DELIVERED", "1 Main", "TRACK")))
                .containsExactly("A return can be requested once");
    }

    private static OrderView order(String status, String line, String tracking) {
        return new OrderView(UUID.randomUUID(), UUID.randomUUID(), status, BigDecimal.ONE, null, List.of(),
                Instant.now(), Instant.now(), false, tracking, null, null, null, null, line, null, "Tehran", null, null, null, "IR", 0, 0L);
    }
}
