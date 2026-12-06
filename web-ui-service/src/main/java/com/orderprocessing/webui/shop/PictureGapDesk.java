package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.ProductView;

import java.util.ArrayList;
import java.util.List;

public final class PictureGapDesk {
    public static final int LIMIT = 50;

    private final List<PictureGapLine> lines;
    private final boolean truncated;

    private PictureGapDesk(List<PictureGapLine> lines, boolean truncated) {
        this.lines = List.copyOf(lines);
        this.truncated = truncated;
    }

    public static PictureGapDesk from(List<ProductView> products) {
        if (products == null) {
            return new PictureGapDesk(List.of(), false);
        }
        List<PictureGapLine> gaps = new ArrayList<>();
        for (ProductView product : products) {
            if (product == null || !product.active() || product.pictureId() != null) {
                continue;
            }
            gaps.add(new PictureGapLine(product.id(), product.name(), product.sku()));
        }
        boolean truncated = gaps.size() > LIMIT;
        return new PictureGapDesk(gaps.stream().limit(LIMIT).toList(), truncated);
    }

    public List<PictureGapLine> lines() {
        return lines;
    }

    public boolean empty() {
        return lines.isEmpty();
    }

    public boolean truncated() {
        return truncated;
    }
}
