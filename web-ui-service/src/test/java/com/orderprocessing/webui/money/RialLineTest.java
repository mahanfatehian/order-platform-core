package com.orderprocessing.webui.money;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RialLineTest {
    @Test
    void oneRialStaysOneRial() {
        RialLine line = new RialLine(29L, 1L);

        assertThat(line.chargedMinor()).isEqualTo(30L);
    }

    @Test
    void aZeroTaxLineDoesNotAddAHundred() {
        assertThat(new RialLine(100L, 0L).chargedMinor()).isEqualTo(100L);
    }
}
