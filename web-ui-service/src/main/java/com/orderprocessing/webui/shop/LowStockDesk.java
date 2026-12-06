package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.InventoryView;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class LowStockDesk {
    public static final int THRESHOLD = 5;
    public static final int LIMIT = 50;

    private final List<LowStockLine> lines;
    private final boolean truncated;

    private LowStockDesk(List<LowStockLine> lines, boolean truncated) {
        this.lines = List.copyOf(lines);
        this.truncated = truncated;
    }

    public static LowStockDesk from(List<InventoryView> inventory) {
        if (inventory == null) {
            return new LowStockDesk(List.of(), false);
        }
        List<LowStockLine> low = new ArrayList<>();
        for (InventoryView item : inventory) {
            if (item == null || item.availableQuantity() > THRESHOLD) {
                continue;
            }
            low.add(new LowStockLine(item.productId(), item.productName(), item.sku(), item.availableQuantity()));
        }
        low.sort(Comparator.comparingInt(LowStockLine::available));
        boolean truncated = low.size() > LIMIT;
        return new LowStockDesk(low.stream().limit(LIMIT).toList(), truncated);
    }

    public List<LowStockLine> lines() {
        return lines;
    }

    public boolean empty() {
        return lines.isEmpty();
    }

    public boolean truncated() {
        return truncated;
    }
}
