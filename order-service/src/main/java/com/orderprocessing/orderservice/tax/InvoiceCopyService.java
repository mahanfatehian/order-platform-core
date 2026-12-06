package com.orderprocessing.orderservice.tax;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class InvoiceCopyService {
    private final InvoiceCopyRepository copies;
    private final TaxInvoiceRepository invoices;

    public InvoiceCopyService(InvoiceCopyRepository copies, TaxInvoiceRepository invoices) {
        this.copies = copies;
        this.invoices = invoices;
    }

    @Transactional
    public InvoiceCopy copyIfAbsent(TaxInvoice invoice) {
        return copies.findByOrderId(invoice.getOrderId())
                .map(InvoiceCopyRow::toCopy)
                .orElseGet(() -> copies.save(InvoiceCopyRow.from(InvoiceCopy.from(invoice), Instant.now())).toCopy());
    }

    @Transactional(readOnly = true)
    public Optional<InvoiceCopy> find(java.util.UUID orderId) {
        return copies.findByOrderId(orderId).map(InvoiceCopyRow::toCopy);
    }

    @Transactional(readOnly = true)
    public InvoiceCopyPage owned(java.util.UUID userId) {
        if (userId == null) {
            return new InvoiceCopyPage(java.util.List.of(), false);
        }
        var rows = copies.findOwned(userId, org.springframework.data.domain.PageRequest.of(0, InvoiceCopyPage.LIMIT + 1));
        boolean truncated = rows.size() > InvoiceCopyPage.LIMIT;
        var page = rows.stream().limit(InvoiceCopyPage.LIMIT).map(InvoiceCopyRow::toCopy).toList();
        return new InvoiceCopyPage(page, truncated);
    }

    @Transactional(readOnly = true)
    public InvoiceCopyPage latest() {
        var rows = copies.findAllByOrderByCopiedAtDescIdDesc(PageRequest.of(0, InvoiceCopyPage.LIMIT + 1));
        boolean truncated = rows.size() > InvoiceCopyPage.LIMIT;
        var page = rows.stream().limit(InvoiceCopyPage.LIMIT).map(InvoiceCopyRow::toCopy).toList();
        return new InvoiceCopyPage(page, truncated);
    }

    @Transactional
    public Optional<InvoiceCopy> copyIssued(java.util.UUID orderId) {
        return invoices.findByOrderId(orderId).map(this::copyIfAbsent);
    }
}
