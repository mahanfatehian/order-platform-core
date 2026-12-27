package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class ReturnOfferTest {
    @Test
    void zeroDaysClosesTheOffer() {
        assertThat(ReturnOffer.sentence(0, Instant.now(), Instant.now())).contains("does not take a return");
    }

    @Test
    void aRequestInsideTheStoredWindowStaysOpen() {
        Instant delivered = Instant.parse("2026-12-01T00:00:00Z");
        assertThat(ReturnOffer.sentence(7, delivered, delivered.plusSeconds(3600))).contains("may still");
    }

    @Test
    void aRequestAfterTheStoredWindowIsClosed() {
        Instant delivered = Instant.parse("2026-12-01T00:00:00Z");
        assertThat(ReturnOffer.sentence(1, delivered, delivered.plus(java.time.Duration.ofDays(2))))
                .contains("closed");
    }
}
