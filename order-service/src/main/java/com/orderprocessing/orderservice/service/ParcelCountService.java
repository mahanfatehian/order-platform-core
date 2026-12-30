package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.ParcelCountResponse;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.model.ParcelCountRecord;
import com.orderprocessing.orderservice.repository.OrderRepository;
import com.orderprocessing.orderservice.repository.ParcelCountRepository;
import com.orderprocessing.orderservice.shop.ParcelCount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Stores how many parcels a packaged order used. The order status is only read.
 */
@Service
public class ParcelCountService {
    private final OrderRepository orders;
    private final ParcelCountRepository counts;

    public ParcelCountService(OrderRepository orders, ParcelCountRepository counts) {
        this.orders = orders;
        this.counts = counts;
    }

    @Transactional
    public ParcelCountResponse store(UUID orderId, Integer pieces) {
        Order order = requireOrder(orderId);
        if (!ParcelCount.canStore(order.getStatus())) {
            throw new IllegalArgumentException("A parcel count is stored only while the order is packaged.");
        }
        int cleaned = ParcelCount.clean(pieces);
        Optional<ParcelCountRecord> existing = counts.findById(orderId);
        if (existing.isPresent()) {
            if (existing.get().getPieces() == cleaned) {
                return toResponse(existing.get(), order.getStatus());
            }
            throw new IllegalArgumentException("A parcel count is stored once.");
        }
        ParcelCountRecord row = new ParcelCountRecord();
        row.setOrderId(orderId);
        row.setPieces(cleaned);
        row.setCreatedAt(Instant.now());
        counts.save(row);
        return toResponse(row, order.getStatus());
    }

    @Transactional(readOnly = true)
    public List<ParcelCountResponse> list() {
        List<ParcelCountRecord> rows = counts.findAllByOrderByCreatedAtDescOrderIdAsc();
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<ParcelCountResponse> result = new ArrayList<>();
        for (ParcelCountRecord row : rows) {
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

    private static ParcelCountResponse toResponse(ParcelCountRecord row, Order.Status status) {
        return new ParcelCountResponse(row.getOrderId(), row.getPieces(),
                status == null ? "" : status.name(), row.getCreatedAt());
    }
}
