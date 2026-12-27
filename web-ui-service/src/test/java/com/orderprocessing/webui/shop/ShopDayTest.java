package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;

import static org.assertj.core.api.Assertions.assertThat;

class ShopDayTest {
    @Test
    void aMissingScheduleIsOpen() {
        assertThat(ShopDay.openOn(null, DayOfWeek.FRIDAY)).isTrue();
    }

    @Test
    void anEmptyScheduleIsClosed() {
        assertThat(ShopDay.openOn("", DayOfWeek.FRIDAY)).isFalse();
        assertThat(ShopDay.openOn("SAT", DayOfWeek.FRIDAY)).isFalse();
        assertThat(ShopDay.openOn("FRI", DayOfWeek.FRIDAY)).isTrue();
    }
}
