package com.orderprocessing.orderservice.tax;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InvoiceCopyServiceTest {
    @Mock InvoiceCopyRepository copies;
    @Mock TaxInvoiceRepository invoices;

    @Test
    void theFirstCopyStoresTheInvoiceAmounts() {
        TaxInvoice invoice = invoice();
        when(copies.findByOrderId(invoice.getOrderId())).thenReturn(Optional.empty());
        when(copies.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        InvoiceCopy stored = new InvoiceCopyService(copies, invoices).copyIfAbsent(invoice);

        assertThat(stored.goodsMinor()).isEqualTo(1000L);
        assertThat(stored.taxMinor()).isEqualTo(100L);
        assertThat(stored.chargedMinor()).isEqualTo(1100L);
        verify(copies).save(any());
    }

    @Test
    void aSecondCopyDoesNotWriteAgain() {
        TaxInvoice invoice = invoice();
        InvoiceCopyRow existing = InvoiceCopyRow.from(InvoiceCopy.from(invoice), Instant.now());
        when(copies.findByOrderId(invoice.getOrderId())).thenReturn(Optional.of(existing));

        InvoiceCopy again = new InvoiceCopyService(copies, invoices).copyIfAbsent(invoice);

        assertThat(again).isEqualTo(existing.toCopy());
        verify(copies, never()).save(any());
    }

    @Test
    void copyingAnOrderWithNoInvoiceWritesNothing() {
        UUID orderId = UUID.randomUUID();
        when(invoices.findByOrderId(orderId)).thenReturn(Optional.empty());

        assertThat(new InvoiceCopyService(copies, invoices).copyIssued(orderId)).isEmpty();
        verify(copies, never()).save(any());
    }

    private static TaxInvoice invoice() {
        TaxInvoice invoice = new TaxInvoice();
        invoice.setOrderId(UUID.randomUUID());
        invoice.setGoodsMinor(1000L);
        invoice.setRateBps(1000);
        invoice.setTaxMinor(100L);
        invoice.setChargedMinor(1100L);
        return invoice;
    }
}
