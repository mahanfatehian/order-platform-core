package com.orderprocessing.webui.money;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LedgerRefundTest {
    @Test
    void aRefundIsOnce() {
        assertThat(LedgerReading.of("REFUND", 100).sentence()).contains("once");
    }
}
