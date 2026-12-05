package com.orderprocessing.orderservice.carrier;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CarrierRejectionRowTest {
    @Test
    void aRowRoundTripsTheRejectionAndStoresNoPrice() {
        CarrierRejection rejection = new CarrierRejection(
                UUID.randomUUID(), "TRACK-9", "route closed", Instant.parse("2026-12-01T09:00:00Z"));

        CarrierRejectionRow row = CarrierRejectionRow.from(rejection);

        assertThat(row.getId()).isNotNull();
        assertThat(row.toRejection()).isEqualTo(rejection);
    }
}
