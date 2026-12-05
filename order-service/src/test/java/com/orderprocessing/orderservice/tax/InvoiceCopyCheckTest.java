package com.orderprocessing.orderservice.tax;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class InvoiceCopyCheckTest {
    @Test
    void aCopyThatAddsUpPasses() {
        InvoiceCopy copy = new InvoiceCopy(UUID.randomUUID(), 1000L, 1000, 100L, 1100L);

        assertThat(InvoiceCopyCheck.addsUp(List.of(copy))).isTrue();
    }

    @Test
    void aMissingListPasses() {
        assertThat(InvoiceCopyCheck.addsUp(null)).isTrue();
    }
}
