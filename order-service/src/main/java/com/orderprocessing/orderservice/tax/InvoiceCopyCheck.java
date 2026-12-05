package com.orderprocessing.orderservice.tax;

import java.util.List;

public final class InvoiceCopyCheck {
    private InvoiceCopyCheck() {
    }

    public static boolean addsUp(List<InvoiceCopy> copies) {
        if (copies == null) {
            return true;
        }
        return copies.stream().allMatch(copy -> copy.goodsMinor() + copy.taxMinor() == copy.chargedMinor());
    }
}
