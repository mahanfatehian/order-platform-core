package com.orderprocessing.orderservice.tax;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "invoice_copies")
public class InvoiceCopyRow {
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "order_id", nullable = false, updatable = false)
    private UUID orderId;

    @Column(name = "goods_minor", nullable = false, updatable = false)
    private long goodsMinor;

    @Column(name = "rate_bps", nullable = false, updatable = false)
    private int rateBps;

    @Column(name = "tax_minor", nullable = false, updatable = false)
    private long taxMinor;

    @Column(name = "charged_minor", nullable = false, updatable = false)
    private long chargedMinor;

    @Column(name = "copied_at", nullable = false, updatable = false)
    private Instant copiedAt;

    public InvoiceCopy toCopy() {
        return new InvoiceCopy(orderId, goodsMinor, rateBps, taxMinor, chargedMinor);
    }

    public static InvoiceCopyRow from(InvoiceCopy copy, Instant copiedAt) {
        InvoiceCopyRow row = new InvoiceCopyRow();
        row.setId(UUID.randomUUID());
        row.setOrderId(copy.orderId());
        row.setGoodsMinor(copy.goodsMinor());
        row.setRateBps(copy.rateBps());
        row.setTaxMinor(copy.taxMinor());
        row.setChargedMinor(copy.chargedMinor());
        row.setCopiedAt(copiedAt);
        return row;
    }
}
