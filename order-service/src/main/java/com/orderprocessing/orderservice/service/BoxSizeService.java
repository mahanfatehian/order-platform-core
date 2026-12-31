package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.BoxSizeResponse;
import com.orderprocessing.orderservice.model.BoxSizeRecord;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.repository.BoxSizeRepository;
import com.orderprocessing.orderservice.repository.OrderRepository;
import com.orderprocessing.orderservice.shop.BoxSize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Stores the box used for a packaged order. Status and money are only read.
 */
@Service
public class BoxSizeService {
    private final OrderRepository orders;
    private final BoxSizeRepository sizes;

    public BoxSizeService(OrderRepository orders, BoxSizeRepository sizes) {
        this.orders = orders;
        this.sizes = sizes;
    }

    @Transactional
    public BoxSizeResponse store(UUID orderId, String boxSize) {
        Order order = requireOrder(orderId);
        if (!BoxSize.canStore(order.getStatus())) {
            throw new IllegalArgumentException("A box size is stored only while the order is packaged.");
        }
        String cleaned = BoxSize.clean(boxSize);
        Optional<BoxSizeRecord> existing = sizes.findById(orderId);
        if (existing.isPresent()) {
            if (cleaned.equals(existing.get().getBoxSize())) {
                return toResponse(existing.get(), order.getStatus());
            }
            throw new IllegalArgumentException("A box size is stored once.");
        }
        BoxSizeRecord row = new BoxSizeRecord();
        row.setOrderId(orderId);
        row.setBoxSize(cleaned);
        row.setCreatedAt(Instant.now());
        sizes.save(row);
        return toResponse(row, order.getStatus());
    }

    @Transactional(readOnly = true)
    public List<BoxSizeResponse> list() {
        List<BoxSizeRecord> rows = sizes.findAllByOrderByCreatedAtDescOrderIdAsc();
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<BoxSizeResponse> result = new ArrayList<>();
        for (BoxSizeRecord row : rows) {
            orders.findById(row.getOrderId())
                    .ifPresent(order -> result.add(toResponse(row, order.getStatus())));
        }
        return result;
    }

    private Order requireOrder(UUID orderId) {
        if (orderId == null) {
            throw new IllegalArgumentException("That order was not found.");
        }
        return orders.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("That order was not found."));
    }

    private static BoxSizeResponse toResponse(BoxSizeRecord row, Order.Status status) {
        return new BoxSizeResponse(row.getOrderId(), row.getBoxSize(),
                status == null ? "" : status.name(), row.getCreatedAt());
    }
}
