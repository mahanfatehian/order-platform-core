package com.orderprocessing.webui.money;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LedgerCreditTest {
    @Test
    void aCreditIsNamedAndNotAddedAgain() {
        assertThat(LedgerReading.of("CREDIT", 2500).sentence()).contains("did not add");
        assertThat(LedgerReading.of("CREDIT", 2500).amount()).isEqualTo("2,500 rials");
    }
}
