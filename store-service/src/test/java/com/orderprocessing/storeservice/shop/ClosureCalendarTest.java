package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ClosureCalendarTest {
    @Test
    void aListedDateIsClosed() {
        LocalDate friday = LocalDate.parse("2026-12-18");
        assertThat(ClosureCalendar.closed(Set.of(friday), friday)).isTrue();
    }

    @Test
    void aMissingSetOrDayDoesNotCloseByTheCalendar() {
        LocalDate friday = LocalDate.parse("2026-12-18");
        assertThat(ClosureCalendar.closed(null, friday)).isFalse();
        assertThat(ClosureCalendar.closed(Set.of(friday), null)).isFalse();
        assertThat(ClosureCalendar.closed(Set.of(), friday)).isFalse();
    }
}
