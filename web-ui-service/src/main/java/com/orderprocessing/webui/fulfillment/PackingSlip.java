package com.orderprocessing.webui.fulfillment;

import com.orderprocessing.webui.dto.OrderItemView;
import com.orderprocessing.webui.dto.OrderView;

import java.util.List;
import java.util.UUID;

public record PackingSlip(UUID orderId, List<Line> lines, ShipSnapshot shipTo, String courierNote) {
    public PackingSlip {
        lines = lines == null ? List.of() : List.copyOf(lines);
        courierNote = courierNote == null ? "" : courierNote;
    }

    public PackingSlip(UUID orderId, List<Line> lines, ShipSnapshot shipTo) {
        this(orderId, lines, shipTo, "");
    }

    public record Line(String name, int quantity) {
        public Line {
            name = name == null ? "" : name;
        }
    }

    public static PackingSlip from(OrderView order) {
        if (order == null || order.id() == null) {
            throw new IllegalArgumentException("A packing slip needs an order");
        }
        List<Line> lines = order.items().stream()
                .map(item -> new Line(item.productName(), item.quantity()))
                .toList();
        return new PackingSlip(order.id(), lines, ShipSnapshot.from(order), order.courierNote());
    }

    public int unitCount() {
        return lines.stream().mapToInt(Line::quantity).sum();
    }

    public List<String> lineNames() {
        return lines.stream().map(Line::name).toList();
    }
}
