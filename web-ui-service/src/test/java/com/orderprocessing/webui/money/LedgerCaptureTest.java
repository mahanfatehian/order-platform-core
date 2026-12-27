package com.orderprocessing.webui.money;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LedgerCaptureTest {
    @Test
    void aCaptureDoesNotEditTheBalanceHere() {
        assertThat(LedgerReading.of("CAPTURE", 100).sentence()).contains("not edited");
    }
}
