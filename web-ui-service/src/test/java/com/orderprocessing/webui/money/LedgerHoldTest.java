package com.orderprocessing.webui.money;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LedgerHoldTest {
    @Test
    void aHoldIsNotSpent() {
        assertThat(LedgerReading.of("hold", 100).sentence()).contains("Not spent");
    }
}
