package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.InvoiceCopyPageView;
import com.orderprocessing.webui.dto.InvoiceCopyView;

import java.util.ArrayList;
import java.util.List;

public final class InvoiceCopyMapper {
    private InvoiceCopyMapper() {
    }

    public static InvoiceCopyDesk toDesk(InvoiceCopyPageView page) {
        if (page == null) {
            return new InvoiceCopyDesk(List.of(), false);
        }
        List<InvoiceCopyLine> lines = new ArrayList<>();
        for (InvoiceCopyView copy : page.copies()) {
            if (copy == null || !copy.addsUp()) {
                continue;
            }
            if (lines.size() == InvoiceCopyDesk.LIMIT) {
                return new InvoiceCopyDesk(lines, true);
            }
            lines.add(new InvoiceCopyLine(copy.orderId(), copy.goodsMinor(), copy.rateBps(),
                    copy.taxMinor(), copy.chargedMinor()));
        }
        return new InvoiceCopyDesk(lines, page.truncated());
    }
}
