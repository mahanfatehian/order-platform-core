package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.OrderView;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class StatusTally {
    public enum Kind {
        PENDING, CONFIRMED, PACKAGED, SHIPPED, DELIVERED, FAILED, CANCELLED, OTHER
    }

    private final Map<Kind, Integer> counts;

    private StatusTally(Map<Kind, Integer> counts) {
        this.counts = Map.copyOf(counts);
    }

    public static StatusTally from(List<OrderView> orders) {
        Map<Kind, Integer> counts = new EnumMap<>(Kind.class);
        for (Kind kind : Kind.values()) {
            counts.put(kind, 0);
        }
        if (orders != null) {
            for (OrderView order : orders) {
                Kind kind = kindOf(order == null ? null : order.status());
                counts.put(kind, counts.get(kind) + 1);
            }
        }
        return new StatusTally(counts);
    }

    public int count(Kind kind) {
        return counts.getOrDefault(kind, 0);
    }

    public int total() {
        return counts.values().stream().mapToInt(Integer::intValue).sum();
    }

    private static Kind kindOf(String status) {
        if (status == null || status.isBlank()) {
            return Kind.OTHER;
        }
        try {
            return Kind.valueOf(status);
        } catch (IllegalArgumentException ignored) {
            return Kind.OTHER;
        }
    }
}
