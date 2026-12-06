package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.CarrierRejectionPageView;
import com.orderprocessing.webui.dto.CarrierRejectionView;

import java.util.ArrayList;
import java.util.List;

public final class CarrierRejectionMapper {
    private CarrierRejectionMapper() {
    }

    public static CarrierRejectionDesk toDesk(CarrierRejectionPageView page) {
        if (page == null) {
            return new CarrierRejectionDesk(List.of(), false);
        }
        List<CarrierRejectionLine> lines = new ArrayList<>();
        for (CarrierRejectionView rejection : page.rejections()) {
            if (rejection == null || rejection.namesAPrice()) {
                continue;
            }
            if (lines.size() == CarrierRejectionDesk.LIMIT) {
                return new CarrierRejectionDesk(lines, true);
            }
            lines.add(new CarrierRejectionLine(rejection.orderId(), rejection.trackingReference(),
                    rejection.reason(), rejection.rejectedAt()));
        }
        return new CarrierRejectionDesk(lines, page.truncated());
    }
}
