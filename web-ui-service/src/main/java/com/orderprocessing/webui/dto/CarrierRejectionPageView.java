package com.orderprocessing.webui.dto;

import java.util.List;

public record CarrierRejectionPageView(List<CarrierRejectionView> rejections, boolean truncated) {
    public CarrierRejectionPageView {
        rejections = rejections == null ? List.of() : List.copyOf(rejections);
    }

    public static CarrierRejectionPageView empty() {
        return new CarrierRejectionPageView(List.of(), false);
    }
}
