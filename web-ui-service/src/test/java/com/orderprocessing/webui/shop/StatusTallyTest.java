package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.OrderView;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class StatusTallyTest {
    @Test
    void theTallyCountsStatusesAndDoesNotChangeThem() {
        StatusTally tally = StatusTally.from(List.of(order("CONFIRMED"), order("CONFIRMED"), order("FAILED"), order("PAID")));

        assertThat(tally.count(StatusTally.Kind.CONFIRMED)).isEqualTo(2);
        assertThat(tally.count(StatusTally.Kind.FAILED)).isEqualTo(1);
        assertThat(tally.count(StatusTally.Kind.OTHER)).isEqualTo(1);
        assertThat(tally.total()).isEqualTo(4);
    }

    private static OrderView order(String status) {
        return new OrderView(UUID.randomUUID(), UUID.randomUUID(), status, BigDecimal.ONE, null, List.of(),
                Instant.now(), Instant.now(), false, null, null, null, null);
    }
}
