package com.orderprocessing.orderservice.tax;

import java.util.UUID;

public record InvoiceCopy(UUID orderId, long goodsMinor, int rateBps, long taxMinor, long chargedMinor) {
    public InvoiceCopy {
        if (orderId == null) {
            throw new IllegalArgumentException("An invoice copy needs an order");
        }
        if (goodsMinor < 0 || taxMinor < 0 || chargedMinor < 0) {
            throw new IllegalArgumentException("An invoice copy cannot hold a negative rial amount");
        }
        if (rateBps < 0 || rateBps > 10_000) {
            throw new IllegalArgumentException("An invoice copy rate must stay between 0 and 10000 basis points");
        }
        if (goodsMinor + taxMinor != chargedMinor) {
            throw new IllegalArgumentException("An invoice copy must add goods and tax to the charged amount");
        }
    }

    public static InvoiceCopy from(TaxInvoice invoice) {
        return new InvoiceCopy(invoice.getOrderId(), invoice.getGoodsMinor(), invoice.getRateBps(),
                invoice.getTaxMinor(), invoice.getChargedMinor());
    }
}
