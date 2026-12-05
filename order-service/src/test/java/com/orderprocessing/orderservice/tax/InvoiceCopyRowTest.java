package com.orderprocessing.orderservice.tax;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class InvoiceCopyRowTest {
    @Test
    void aRowRoundTripsTheCopyAndDoesNotStoreACustomerName() {
        InvoiceCopy copy = new InvoiceCopy(UUID.randomUUID(), 2900L, 1000, 290L, 3190L);
        Instant copiedAt = Instant.parse("2026-12-01T08:00:00Z");

        InvoiceCopyRow row = InvoiceCopyRow.from(copy, copiedAt);

        assertThat(row.getId()).isNotNull();
        assertThat(row.getCopiedAt()).isEqualTo(copiedAt);
        assertThat(row.toCopy()).isEqualTo(copy);
    }
}
