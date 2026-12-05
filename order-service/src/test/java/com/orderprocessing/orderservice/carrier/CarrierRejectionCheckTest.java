package com.orderprocessing.orderservice.carrier;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CarrierRejectionCheckTest {
    @Test
    void aReasonWithoutAPricePasses() {
        CarrierRejection rejection = new CarrierRejection(UUID.randomUUID(), "TRACK-1", "route closed", Instant.now());

        assertThat(CarrierRejectionCheck.hasNoPrice(List.of(rejection))).isTrue();
    }

    @Test
    void aReasonThatNamesAPriceFails() {
        CarrierRejection rejection = new CarrierRejection(UUID.randomUUID(), "TRACK-1", "price missing", Instant.now());

        assertThat(CarrierRejectionCheck.hasNoPrice(List.of(rejection))).isFalse();
    }
}
