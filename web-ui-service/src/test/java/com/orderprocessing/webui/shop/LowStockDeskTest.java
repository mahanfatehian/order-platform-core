package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.InventoryView;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class LowStockDeskTest {
    @Test
    void theDeskKeepsOnlyRowsAtOrBelowTheThresholdAndDoesNotChangeQuantity() {
        InventoryView low = item("Low", 2);
        InventoryView enough = item("Enough", 6);

        LowStockDesk desk = LowStockDesk.from(List.of(enough, low));

        assertThat(desk.lines()).extracting(LowStockLine::name).containsExactly("Low");
        assertThat(desk.lines().getFirst().available()).isEqualTo(2);
    }

    private static InventoryView item(String name, int available) {
        return new InventoryView(UUID.randomUUID(), name, "SKU", available, 0, available, Instant.now());
    }
}
