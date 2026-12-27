package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class SellTodayTest {
    private static final LocalDate FRIDAY = LocalDate.parse("2026-12-18");

    @Test
    void anOpenDayWithAPicturedProductCanTakeAnOrder() {
        assertThat(SellToday.canTakeOrder("FRI", FRIDAY, 1)).isTrue();
        assertThat(SellToday.nextDay("FRI", FRIDAY)).isNull();
    }

    @Test
    void aClosedDayNamesTheNextOpenDayAndDoesNotSell() {
        assertThat(SellToday.canTakeOrder("SAT", FRIDAY, 3)).isFalse();
        assertThat(SellToday.nextDay("SAT", FRIDAY)).isEqualTo(DayOfWeek.SATURDAY);
    }

    @Test
    void aShelfWithNoPictureCannotSell() {
        assertThat(SellToday.canTakeOrder(ShopHours.EVERY_DAY, FRIDAY, 0)).isFalse();
    }

    @Test
    void fridayIsOpenByWeekdayButAClosureDateDoesNotSell() {
        assertThat(ShopHours.openToday(ShopHours.EVERY_DAY, FRIDAY)).isTrue();
        assertThat(SellToday.canTakeOrder(ShopHours.EVERY_DAY, FRIDAY, 2, Set.of(FRIDAY))).isFalse();
        assertThat(SellToday.canTakeOrder(ShopHours.EVERY_DAY, FRIDAY, 2, Set.of())).isTrue();
        assertThat(SellToday.canTakeOrder(ShopHours.EVERY_DAY, FRIDAY, 0, Set.of())).isFalse();
    }
}
