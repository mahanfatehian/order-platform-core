package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class ShopPromiseTest {
    @Test
    void anOpenShelfWithAPictureCanSell() {
        ShopPromise.Promise promise = ShopPromise.of("FRI", 14, 2, LocalDate.parse("2026-12-18"));
        assertThat(promise.canSell()).isTrue();
        assertThat(promise.lines()).anyMatch(line -> line.contains("14 days"));
    }

    @Test
    void aClosedShelfNamesTheNextDayAndDoesNotSell() {
        ShopPromise.Promise promise = ShopPromise.of("SAT", 0, 2, LocalDate.parse("2026-12-18"));
        assertThat(promise.canSell()).isFalse();
        assertThat(promise.lines().get(0)).contains("Saturday");
        assertThat(promise.lines()).anyMatch(line -> line.contains("does not take a return"));
    }

    @Test
    void noPictureMeansTheShelfCannotSell() {
        ShopPromise.Promise promise = ShopPromise.of(ShopHours.EVERY_DAY, 30, 0, LocalDate.parse("2026-12-18"));
        assertThat(promise.canSell()).isFalse();
        assertThat(promise.lines().get(0)).contains("No pictured product");
    }
}
