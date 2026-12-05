package com.orderprocessing.orderservice.carrier;

import java.util.List;

public final class CarrierRejectionCheck {
    private CarrierRejectionCheck() {
    }

    public static boolean hasNoPrice(List<CarrierRejection> rejections) {
        if (rejections == null) {
            return true;
        }
        return rejections.stream().allMatch(rejection -> !rejection.reason().toLowerCase().contains("rial")
                && !rejection.reason().toLowerCase().contains("price"));
    }
}
