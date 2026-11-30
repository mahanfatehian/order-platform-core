package com.orderprocessing.webui.fulfillment;

import com.orderprocessing.webui.dto.OrderView;

public record ShipSnapshot(
        String shipRecipient,
        String shipLine1,
        String shipLine2,
        String shipCity,
        String shipRegion,
        String shipPostalCode,
        String shipPhone,
        String shipCountry
) {
    public static ShipSnapshot from(OrderView order) {
        return new ShipSnapshot(
                order.shipRecipient(),
                order.shipLine1(),
                order.shipLine2(),
                order.shipCity(),
                order.shipRegion(),
                order.shipPostalCode(),
                order.shipPhone(),
                order.shipCountry());
    }

    public boolean stored() {
        return present(shipRecipient) && present(shipLine1) && present(shipCity)
                && present(shipRegion) && present(shipPostalCode) && present(shipPhone)
                && present(shipCountry);
    }

    private static boolean present(String value) {
        return value != null && !value.isBlank();
    }
}
