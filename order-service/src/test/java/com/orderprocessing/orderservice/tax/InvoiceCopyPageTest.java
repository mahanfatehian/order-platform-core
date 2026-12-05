package com.orderprocessing.orderservice.tax;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InvoiceCopyPageTest {
    @Test
    void aPageKeepsTheCopiesAndSaysWhenTheReadStoppedEarly() {
        InvoiceCopy copy = new InvoiceCopy(UUID.randomUUID(), 10L, 0, 0L, 10L);

        InvoiceCopyPage page = new InvoiceCopyPage(List.of(copy), true);

        assertThat(page.size()).isEqualTo(1);
        assertThat(page.truncated()).isTrue();
        assertThat(page.copies()).containsExactly(copy);
    }

    @Test
    void aMissingListIsAnEmptyPage() {
        InvoiceCopyPage page = new InvoiceCopyPage(null, false);

        assertThat(page.copies()).isEmpty();
        assertThat(page.truncated()).isFalse();
    }

    @Test
    void aPageRefusesMoreThanTheReadLimit() {
        List<InvoiceCopy> tooMany = IntStream.range(0, InvoiceCopyPage.LIMIT + 1)
                .mapToObj(ignored -> new InvoiceCopy(UUID.randomUUID(), 1L, 0, 0L, 1L))
                .toList();

        assertThatThrownBy(() -> new InvoiceCopyPage(tooMany, false))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("50");
    }
}
