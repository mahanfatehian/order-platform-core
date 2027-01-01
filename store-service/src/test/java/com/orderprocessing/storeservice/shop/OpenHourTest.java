package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OpenHourTest {
    @Test
    void aMorningHourIsKept() {
        assertThat(OpenHour.clean(" 8 ")).isEqualTo(8);
        assertThat(OpenHour.clean("7")).isEqualTo(7);
        assertThat(OpenHour.clean("11")).isEqualTo(11);
    }

    @Test
    void aPriceAnEveningHourAndABlankValueAreRefused() {
        assertThatThrownBy(() -> OpenHour.clean(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("An open hour needs an hour");
        assertThatThrownBy(() -> OpenHour.clean("9 price"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("An open hour is not a price");
        assertThatThrownBy(() -> OpenHour.clean("18"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("An open hour is from 7 to 11");
        assertThatThrownBy(() -> OpenHour.clean("6"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("An open hour is from 7 to 11");
    }

    @Test
    void readingTheHourDoesNotPackOrCharge() {
        assertThat(OpenHour.packs()).isFalse();
        assertThat(OpenHour.affectsWallet()).isFalse();
    }
}
