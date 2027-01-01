package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PreparationDaysTest {
    @Test
    void aWaitFromZeroToFourteenIsKept() {
        assertThat(PreparationDays.clean(" 0 ")).isZero();
        assertThat(PreparationDays.clean("3")).isEqualTo(3);
        assertThat(PreparationDays.clean("14")).isEqualTo(14);
        assertThat(PreparationDays.promised(0)).isFalse();
        assertThat(PreparationDays.promised(3)).isTrue();
    }

    @Test
    void aPriceALongWaitAndABlankValueAreRefused() {
        assertThatThrownBy(() -> PreparationDays.clean(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Preparation days need a number");
        assertThatThrownBy(() -> PreparationDays.clean("2 toman"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Preparation days are not a price");
        assertThatThrownBy(() -> PreparationDays.clean("15"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Preparation days are from 0 to 14");
        assertThatThrownBy(() -> PreparationDays.clean("3.5"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Preparation days are a whole number");
    }

    @Test
    void readingTheWaitDoesNotChangePriceOrStock() {
        assertThat(PreparationDays.changesPrice()).isFalse();
        assertThat(PreparationDays.changesStock()).isFalse();
        assertThat(PreparationDays.shown(true)).isTrue();
        assertThat(PreparationDays.shown(false)).isFalse();
    }
}
