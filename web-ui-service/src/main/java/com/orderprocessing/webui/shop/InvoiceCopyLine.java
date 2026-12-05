package com.orderprocessing.webui.shop;

import java.util.UUID;

public record InvoiceCopyLine(UUID orderId, long goodsMinor, int rateBps, long taxMinor, long chargedMinor) {
    public InvoiceCopyLine {
        if (orderId == null) {
            throw new IllegalArgumentException("An invoice copy line needs an order");
        }
        if (goodsMinor < 0 || taxMinor < 0 || chargedMinor < 0) {
            throw new IllegalArgumentException("An invoice copy line cannot show a negative rial amount");
        }
        if (rateBps < 0 || rateBps > 10_000) {
            throw new IllegalArgumentException("An invoice copy line rate must stay between 0 and 10000");
        }
        if (goodsMinor + taxMinor != chargedMinor) {
            throw new IllegalArgumentException("An invoice copy line must add goods and tax to the charged amount");
        }
    }
}
