package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.GiftNoteResponse;
import com.orderprocessing.orderservice.model.GiftNoteRecord;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.repository.GiftNoteRepository;
import com.orderprocessing.orderservice.repository.OrderRepository;
import com.orderprocessing.orderservice.shop.GiftNote;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Stores one gift note on a confirmed order. Status and money are only read.
 */
@Service
public class GiftNoteService {
    private final OrderRepository orders;
    private final GiftNoteRepository notes;

    public GiftNoteService(OrderRepository orders, GiftNoteRepository notes) {
        this.orders = orders;
        this.notes = notes;
    }

    @Transactional
    public GiftNoteResponse store(UUID customerId, UUID orderId, String note) {
        Order order = requireOrder(orderId);
        if (customerId == null || !customerId.equals(order.getUserId())) {
            throw new IllegalArgumentException("A gift note is stored only by the customer who owns the order.");
        }
        if (!GiftNote.canStore(order.getStatus())) {
            throw new IllegalArgumentException("A gift note is stored only while the order is confirmed.");
        }
        String cleaned = GiftNote.clean(note);
        Optional<GiftNoteRecord> existing = notes.findByOrderId(orderId);
        if (existing.isPresent()) {
            if (cleaned.equals(existing.get().getNote())) {
                return toResponse(existing.get(), order.getStatus());
            }
            throw new IllegalArgumentException("A gift note is stored once.");
        }
        GiftNoteRecord row = new GiftNoteRecord();
        row.setId(UUID.randomUUID());
        row.setOrderId(orderId);
        row.setCustomerId(customerId);
        row.setNote(cleaned);
        row.setCreatedAt(Instant.now());
        notes.save(row);
        return toResponse(row, order.getStatus());
    }

    @Transactional(readOnly = true)
    public List<GiftNoteResponse> mine(UUID customerId) {
        if (customerId == null) {
            return List.of();
        }
        return map(notes.findAllByCustomerIdOrderByCreatedAtAscIdAsc(customerId));
    }

    @Transactional(readOnly = true)
    public List<GiftNoteResponse> queue() {
        return map(notes.findAllByOrderByCreatedAtAscIdAsc());
    }

    private List<GiftNoteResponse> map(List<GiftNoteRecord> rows) {
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<GiftNoteResponse> result = new ArrayList<>();
        for (GiftNoteRecord row : rows) {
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

    private static GiftNoteResponse toResponse(GiftNoteRecord row, Order.Status status) {
        return new GiftNoteResponse(row.getId(), row.getOrderId(), row.getCustomerId(), row.getNote(),
                status == null ? "" : status.name(), row.getCreatedAt());
    }
}
