package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReturnDaysTest {
    @Test
    void aMissingWindowIsThirtyDays() {
        assertThat(ReturnDays.clean(null)).isEqualTo(30);
    }

    @Test
    void zeroMeansTheShopTakesNoReturn() {
        assertThat(ReturnDays.clean(0)).isZero();
    }

    @Test
    void aWindowPastThirtyDaysIsRefused() {
        assertThatThrownBy(() -> ReturnDays.clean(31))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ReturnDays.clean(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
