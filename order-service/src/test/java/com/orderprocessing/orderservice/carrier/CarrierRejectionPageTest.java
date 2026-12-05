package com.orderprocessing.orderservice.carrier;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CarrierRejectionPageTest {
    @Test
    void aPageKeepsTheRejectionsAndSaysWhenTheReadStoppedEarly() {
        CarrierRejection rejection = new CarrierRejection(UUID.randomUUID(), "TRACK-1", "unknown route", Instant.now());

        CarrierRejectionPage page = new CarrierRejectionPage(List.of(rejection), true);

        assertThat(page.size()).isEqualTo(1);
        assertThat(page.truncated()).isTrue();
        assertThat(page.rejections()).containsExactly(rejection);
    }

    @Test
    void aPageRefusesMoreThanTheReadLimit() {
        List<CarrierRejection> tooMany = IntStream.range(0, CarrierRejectionPage.LIMIT + 1)
                .mapToObj(ignored -> new CarrierRejection(UUID.randomUUID(), "TRACK-1", "unknown route", Instant.now()))
                .toList();

        assertThatThrownBy(() -> new CarrierRejectionPage(tooMany, false))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("50");
    }
}
