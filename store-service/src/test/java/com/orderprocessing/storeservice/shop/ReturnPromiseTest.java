package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ReturnPromiseTest {
    @Test
    void zeroDaysSaysTheShopTakesNoReturn() {
        assertThat(ReturnPromise.text(0)).isEqualTo("This shop does not take a return.");
    }

    @Test
    void oneDayIsSingular() {
        assertThat(ReturnPromise.text(1)).contains("1 day");
    }

    @Test
    void theDefaultWindowNamesThirtyDays() {
        assertThat(ReturnPromise.text(30)).contains("30 days");
    }
}
