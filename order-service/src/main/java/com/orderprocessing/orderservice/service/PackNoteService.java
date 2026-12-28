package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.PackNoteResponse;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.model.PackNoteRecord;
import com.orderprocessing.orderservice.repository.OrderRepository;
import com.orderprocessing.orderservice.repository.PackNoteRepository;
import com.orderprocessing.orderservice.shop.PackNote;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Stores one pack note. The order status is only read. This service never packs, ships, or charges.
 */
@Service
public class PackNoteService {
    private final OrderRepository orders;
    private final PackNoteRepository notes;

    public PackNoteService(OrderRepository orders, PackNoteRepository notes) {
        this.orders = orders;
        this.notes = notes;
    }

    @Transactional
    public PackNoteResponse store(UUID orderId, String text) {
        Order order = requireOrder(orderId);
        if (!PackNote.canStore(order.getStatus())) {
            throw new IllegalArgumentException("A pack note is stored only while the order is confirmed or packaged.");
        }
        String cleaned = PackNote.clean(text);
        Optional<PackNoteRecord> existing = notes.findById(orderId);
        if (existing.isPresent()) {
            if (cleaned.equals(existing.get().getNote())) {
                return toResponse(existing.get(), order.getStatus());
            }
            throw new IllegalArgumentException("A pack note is stored once.");
        }
        PackNoteRecord row = new PackNoteRecord();
        row.setOrderId(orderId);
        row.setNote(cleaned);
        row.setCreatedAt(Instant.now());
        notes.save(row);
        return toResponse(row, order.getStatus());
    }

    @Transactional(readOnly = true)
    public List<PackNoteResponse> list() {
        List<PackNoteRecord> rows = notes.findAllByOrderByCreatedAtDescOrderIdAsc();
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<PackNoteResponse> result = new ArrayList<>();
        for (PackNoteRecord row : rows) {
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

    private static PackNoteResponse toResponse(PackNoteRecord row, Order.Status status) {
        return new PackNoteResponse(row.getOrderId(), row.getNote(), status == null ? "" : status.name(),
                row.getCreatedAt());
    }
}
