package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QuietHourTest {
    @Test
    void anEveningHourIsKept() {
        assertThat(QuietHour.clean(" 18 ")).isEqualTo(18);
        assertThat(QuietHour.clean("16")).isEqualTo(16);
        assertThat(QuietHour.clean("21")).isEqualTo(21);
    }

    @Test
    void aPriceAMorningHourAndABlankValueAreRefused() {
        assertThatThrownBy(() -> QuietHour.clean(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A quiet hour needs an hour");
        assertThatThrownBy(() -> QuietHour.clean("18 toman"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A quiet hour is not a price");
        assertThatThrownBy(() -> QuietHour.clean("9"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A quiet hour is from 16 to 21");
        assertThatThrownBy(() -> QuietHour.clean("22"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A quiet hour is from 16 to 21");
    }

    @Test
    void readingTheHourDoesNotShipOrCharge() {
        assertThat(QuietHour.ships()).isFalse();
        assertThat(QuietHour.affectsWallet()).isFalse();
    }
}
