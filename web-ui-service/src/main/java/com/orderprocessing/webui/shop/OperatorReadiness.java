package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.InventoryView;
import com.orderprocessing.webui.dto.OrderView;
import com.orderprocessing.webui.dto.ProductView;

import java.util.List;

public record OperatorReadiness(int lowStock, int missingPictures, int addressGaps, int confirmed, int failed) {
    public OperatorReadiness {
        if (lowStock < 0 || missingPictures < 0 || addressGaps < 0 || confirmed < 0 || failed < 0) {
            throw new IllegalArgumentException("A readiness count cannot be negative");
        }
    }

    public static OperatorReadiness from(List<InventoryView> inventory, List<ProductView> products, List<OrderView> orders) {
        return new OperatorReadiness(
                LowStockDesk.from(inventory).lines().size(),
                PictureGapDesk.from(products).lines().size(),
                ShipAddressGapDesk.from(orders).lines().size(),
                StatusTally.from(orders).count(StatusTally.Kind.CONFIRMED),
                StatusTally.from(orders).count(StatusTally.Kind.FAILED));
    }

    public boolean clear() {
        return lowStock == 0 && missingPictures == 0 && addressGaps == 0 && failed == 0;
    }
}
