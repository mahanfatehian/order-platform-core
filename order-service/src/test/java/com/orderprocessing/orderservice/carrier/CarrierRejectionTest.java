package com.orderprocessing.orderservice.carrier;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CarrierRejectionTest {
    @Test
    void aRejectionKeepsTheReferenceAndTheReason() {
        UUID orderId = UUID.randomUUID();
        Instant when = Instant.parse("2026-12-01T12:00:00Z");

        CarrierRejection rejection = new CarrierRejection(orderId, " TRACK-1 ", " unknown route ", when);

        assertThat(rejection.orderId()).isEqualTo(orderId);
        assertThat(rejection.trackingReference()).isEqualTo("TRACK-1");
        assertThat(rejection.reason()).isEqualTo("unknown route");
        assertThat(rejection.rejectedAt()).isEqualTo(when);
    }

    @Test
    void aBlankReferenceIsRejected() {
        assertThatThrownBy(() -> new CarrierRejection(UUID.randomUUID(), "  ", "unknown route", Instant.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("tracking reference");
    }

    @Test
    void aBlankReasonIsRejected() {
        assertThatThrownBy(() -> new CarrierRejection(UUID.randomUUID(), "TRACK-1", " ", Instant.now()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("reason");
    }
}
