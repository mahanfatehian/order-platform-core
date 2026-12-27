package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShopHoursTest {
    @Test
    void aMissingScheduleStaysOpenEveryDay() {
        assertThat(ShopHours.clean(null)).isEqualTo(ShopHours.EVERY_DAY);
        assertThat(ShopHours.openOn(null, DayOfWeek.FRIDAY)).isTrue();
    }

    @Test
    void aClearedScheduleIsClosedAllWeek() {
        assertThat(ShopHours.clean("  ")).isEmpty();
        assertThat(ShopHours.openOn("", DayOfWeek.MONDAY)).isFalse();
        assertThat(ShopHours.nextOpenDay("", LocalDate.parse("2026-12-19"))).isNull();
    }

    @Test
    void daysAreStoredInWeekOrderWithoutDuplicates() {
        assertThat(ShopHours.clean("fri, MON, fri")).isEqualTo("MON,FRI");
    }

    @Test
    void anUnknownDayIsRefused() {
        assertThatThrownBy(() -> ShopHours.clean("FUNDAY"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("MON");
    }

    @Test
    void fridayIsClosedWhenTheShopOpensOnlyOnSaturday() {
        String hours = ShopHours.clean("SAT");
        LocalDate friday = LocalDate.parse("2026-12-18");
        assertThat(ShopHours.openToday(hours, friday)).isFalse();
        assertThat(ShopHours.nextOpenDay(hours, friday)).isEqualTo(DayOfWeek.SATURDAY);
    }

    @Test
    void aNullDayIsNotOpen() {
        assertThat(ShopHours.openOn(ShopHours.EVERY_DAY, null)).isFalse();
        assertThat(ShopHours.openToday(ShopHours.EVERY_DAY, null)).isFalse();
    }
}
