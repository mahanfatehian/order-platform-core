package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WarrantyDaysTest {
    @Test
    void zeroAndAYearAreKept() {
        assertThat(WarrantyDays.clean(" 0 ")).isZero();
        assertThat(WarrantyDays.clean("365")).isEqualTo(365);
        assertThat(WarrantyDays.stated(0)).isFalse();
        assertThat(WarrantyDays.stated(30)).isTrue();
    }

    @Test
    void aPriceAFractionAndAYearPlusOneAreRefused() {
        assertThatThrownBy(() -> WarrantyDays.clean(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Warranty days need a number");
        assertThatThrownBy(() -> WarrantyDays.clean("12 toman"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Warranty days are not a price");
        assertThatThrownBy(() -> WarrantyDays.clean("1.5"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Warranty days are a whole number");
        assertThatThrownBy(() -> WarrantyDays.clean("366"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Warranty days are from 0 to 365");
    }

    @Test
    void aHiddenProductIsNotShown() {
        assertThat(WarrantyDays.shown(true)).isTrue();
        assertThat(WarrantyDays.shown(false)).isFalse();
    }

    @Test
    void daysDoNotChangePriceOrStock() {
        assertThat(WarrantyDays.changesPrice()).isFalse();
        assertThat(WarrantyDays.changesStock()).isFalse();
    }
}
