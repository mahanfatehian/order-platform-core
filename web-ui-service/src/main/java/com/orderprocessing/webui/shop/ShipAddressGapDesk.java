package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.OrderView;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public final class ShipAddressGapDesk {
    public static final int LIMIT = 50;
    private static final Set<String> NEEDS_ADDRESS = Set.of("CONFIRMED", "PACKAGED", "SHIPPED");

    private final List<ShipAddressGapLine> lines;
    private final boolean truncated;

    private ShipAddressGapDesk(List<ShipAddressGapLine> lines, boolean truncated) {
        this.lines = List.copyOf(lines);
        this.truncated = truncated;
    }

    public static ShipAddressGapDesk from(List<OrderView> orders) {
        if (orders == null) {
            return new ShipAddressGapDesk(List.of(), false);
        }
        List<ShipAddressGapLine> gaps = new ArrayList<>();
        for (OrderView order : orders) {
            if (order == null || order.status() == null || !NEEDS_ADDRESS.contains(order.status())) {
                continue;
            }
            if (order.shipLine1() != null && !order.shipLine1().isBlank()
                    && order.shipCity() != null && !order.shipCity().isBlank()) {
                continue;
            }
            gaps.add(new ShipAddressGapLine(order.id(), order.status()));
        }
        boolean truncated = gaps.size() > LIMIT;
        return new ShipAddressGapDesk(gaps.stream().limit(LIMIT).toList(), truncated);
    }

    public List<ShipAddressGapLine> lines() {
        return lines;
    }

    public boolean empty() {
        return lines.isEmpty();
    }

    public boolean truncated() {
        return truncated;
    }
}
