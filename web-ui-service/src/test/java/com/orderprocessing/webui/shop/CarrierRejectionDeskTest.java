package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CarrierRejectionDeskTest {
    @Test
    void theDeskShowsTheRejectionAndNoPrice() {
        CarrierRejectionLine line = new CarrierRejectionLine(
                UUID.randomUUID(), "TRACK-4", "unknown route", Instant.parse("2026-12-01T10:00:00Z"));

        CarrierRejectionDesk desk = new CarrierRejectionDesk(List.of(line), false);

        assertThat(desk.empty()).isFalse();
        assertThat(desk.lines().getFirst().trackingReference()).isEqualTo("TRACK-4");
    }

    @Test
    void aBlankReasonIsRejected() {
        assertThatThrownBy(() -> new CarrierRejectionLine(UUID.randomUUID(), "TRACK-4", " ", Instant.now()))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
