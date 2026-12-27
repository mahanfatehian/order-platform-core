package com.orderprocessing.webui.money;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LedgerReleaseTest {
    @Test
    void aReleaseIsNotANewCredit() {
        assertThat(LedgerReading.of("RELEASE", 100).sentence()).contains("Not a new credit");
    }
}
