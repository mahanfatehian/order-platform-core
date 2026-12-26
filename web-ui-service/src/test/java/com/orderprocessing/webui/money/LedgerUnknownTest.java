package com.orderprocessing.webui.money;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LedgerUnknownTest {
    @Test
    void anUnknownRowDoesNotChangeTheBalance() {
        assertThat(LedgerReading.of(null, 0).sentence()).contains("does not change");
    }
}
