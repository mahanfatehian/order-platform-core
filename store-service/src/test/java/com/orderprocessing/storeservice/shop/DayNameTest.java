package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;

import static org.assertj.core.api.Assertions.assertThat;

class DayNameTest {
    @Test
    void fridayIsNamedForACustomer() {
        assertThat(DayName.of(DayOfWeek.FRIDAY)).isEqualTo("Friday");
        assertThat(DayName.of(null)).isEmpty();
    }
}
