package com.orderprocessing.webui.dto;

import java.util.UUID;

public record InvoiceCopyView(UUID orderId, long goodsMinor, int rateBps, long taxMinor, long chargedMinor) {
    public InvoiceCopyView {
        if (orderId == null) {
            throw new IllegalArgumentException("An invoice copy needs an order");
        }
        if (goodsMinor < 0 || taxMinor < 0 || chargedMinor < 0) {
            throw new IllegalArgumentException("An invoice copy cannot hold a negative rial amount");
        }
        if (rateBps < 0 || rateBps > 10_000) {
            throw new IllegalArgumentException("An invoice copy rate must stay between 0 and 10000");
        }
    }

    public boolean addsUp() {
        return goodsMinor + taxMinor == chargedMinor;
    }
}
