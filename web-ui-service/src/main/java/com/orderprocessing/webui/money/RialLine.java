package com.orderprocessing.webui.money;

public record RialLine(long goodsMinor, long taxMinor) {
    public RialLine {
        if (goodsMinor < 0 || taxMinor < 0) {
            throw new IllegalArgumentException("A rial line cannot be negative");
        }
    }

    public long chargedMinor() {
        return goodsMinor + taxMinor;
    }
}
