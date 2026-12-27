package com.orderprocessing.orderservice.returns;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class ReturnWindowTest {
    private static final Instant DELIVERED = Instant.parse("2026-12-01T08:00:00Z");

    @Test
    void aRequestOnTheLastStoredDayIsStillOpen() {
        assertThat(ReturnWindow.open(DELIVERED, DELIVERED.plus(java.time.Duration.ofDays(30)), 30)).isTrue();
    }

    @Test
    void theDayAfterTheStoredWindowIsClosed() {
        assertThat(ReturnWindow.open(DELIVERED, DELIVERED.plus(java.time.Duration.ofDays(31)), 30)).isFalse();
    }

    @Test
    void zeroDaysMeansNoReturn() {
        assertThat(ReturnWindow.open(DELIVERED, DELIVERED, 0)).isFalse();
    }

    @Test
    void aRequestBeforeDeliveryIsNotAReturn() {
        assertThat(ReturnWindow.open(DELIVERED, DELIVERED.minusSeconds(1), 30)).isFalse();
        assertThat(ReturnWindow.open(null, DELIVERED, 30)).isFalse();
    }
}
