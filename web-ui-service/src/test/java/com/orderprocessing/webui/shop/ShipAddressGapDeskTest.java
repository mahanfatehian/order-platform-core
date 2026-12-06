package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.OrderView;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ShipAddressGapDeskTest {
    @Test
    void aConfirmedOrderWithoutAStreetIsListedAndACompleteOneIsNot() {
        OrderView missing = order("CONFIRMED", null, null);
        OrderView complete = order("CONFIRMED", "1 Main", "Tehran");

        ShipAddressGapDesk desk = ShipAddressGapDesk.from(List.of(complete, missing));

        assertThat(desk.lines()).extracting(ShipAddressGapLine::orderId).containsExactly(missing.id());
    }

    @Test
    void aPendingOrderIsNotTreatedAsReadyToShip() {
        assertThat(ShipAddressGapDesk.from(List.of(order("PENDING", null, null))).empty()).isTrue();
    }

    private static OrderView order(String status, String line, String city) {
        return new OrderView(UUID.randomUUID(), UUID.randomUUID(), status, BigDecimal.ONE, null, List.of(),
                Instant.now(), Instant.now(), false, null, null, null, null, null, line, null, city, null, null, null, "IR", 0, 0L);
    }
}
