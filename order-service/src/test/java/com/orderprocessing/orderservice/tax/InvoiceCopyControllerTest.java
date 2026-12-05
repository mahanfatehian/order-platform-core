package com.orderprocessing.orderservice.tax;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InvoiceCopyControllerTest {
    @Test
    void theReadReturnsThePageAndDoesNotIssueAnInvoice() {
        InvoiceCopyService copies = mock(InvoiceCopyService.class);
        InvoiceCopyPage page = new InvoiceCopyPage(List.of(new InvoiceCopy(UUID.randomUUID(), 10L, 0, 0L, 10L)), false);
        when(copies.latest()).thenReturn(page);

        assertThat(new InvoiceCopyController(copies).latest()).isSameAs(page);
        verify(copies).latest();
        verify(copies, org.mockito.Mockito.never()).copyIssued(org.mockito.ArgumentMatchers.any());
    }
}
