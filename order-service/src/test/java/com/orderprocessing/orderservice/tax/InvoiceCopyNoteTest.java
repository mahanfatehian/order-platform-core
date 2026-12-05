package com.orderprocessing.orderservice.tax;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InvoiceCopyNoteTest {
    @Test
    void theNoteSaysACopyDoesNotIssue() {
        assertThat(InvoiceCopyNote.standard().text()).contains("does not issue");
    }

    @Test
    void aRewrittenNoteIsRejected() {
        assertThatThrownBy(() -> new InvoiceCopyNote("filed with an authority"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
