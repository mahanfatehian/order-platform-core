package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InvoiceCopyDeskTest {
    @Test
    void theDeskShowsTheCopyAndSaysWhenTheReadStoppedEarly() {
        InvoiceCopyLine line = new InvoiceCopyLine(UUID.randomUUID(), 1000L, 1000, 100L, 1100L);

        InvoiceCopyDesk desk = new InvoiceCopyDesk(List.of(line), true);

        assertThat(desk.empty()).isFalse();
        assertThat(desk.truncated()).isTrue();
        assertThat(desk.lines()).containsExactly(line);
    }

    @Test
    void aLineThatDoesNotAddUpIsRejected() {
        assertThatThrownBy(() -> new InvoiceCopyLine(UUID.randomUUID(), 1000L, 0, 1L, 1000L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("goods and tax");
    }
}
