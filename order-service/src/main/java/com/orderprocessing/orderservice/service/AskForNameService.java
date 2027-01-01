package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.AskForNameResponse;
import com.orderprocessing.orderservice.model.AskForNameRecord;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.repository.AskForNameRepository;
import com.orderprocessing.orderservice.repository.OrderRepository;
import com.orderprocessing.orderservice.shop.AskForName;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Stores the name delivery should ask for. Status and money are only read.
 */
@Service
public class AskForNameService {
    private final OrderRepository orders;
    private final AskForNameRepository names;

    public AskForNameService(OrderRepository orders, AskForNameRepository names) {
        this.orders = orders;
        this.names = names;
    }

    @Transactional
    public AskForNameResponse store(UUID orderId, String name) {
        Order order = requireOrder(orderId);
        if (!AskForName.canStore(order.getStatus())) {
            throw new IllegalArgumentException("An ask-for name is stored only while the order is shipped.");
        }
        String cleaned = AskForName.clean(name);
        Optional<AskForNameRecord> existing = names.findById(orderId);
        if (existing.isPresent()) {
            if (cleaned.equals(existing.get().getName())) {
                return toResponse(existing.get(), order.getStatus());
            }
            throw new IllegalArgumentException("An ask-for name is stored once.");
        }
        AskForNameRecord row = new AskForNameRecord();
        row.setOrderId(orderId);
        row.setName(cleaned);
        row.setCreatedAt(Instant.now());
        names.save(row);
        return toResponse(row, order.getStatus());
    }

    @Transactional(readOnly = true)
    public List<AskForNameResponse> list() {
        List<AskForNameRecord> rows = names.findAllByOrderByCreatedAtDescOrderIdAsc();
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<AskForNameResponse> result = new ArrayList<>();
        for (AskForNameRecord row : rows) {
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

    private static AskForNameResponse toResponse(AskForNameRecord row, Order.Status status) {
        return new AskForNameResponse(row.getOrderId(), row.getName(),
                status == null ? "" : status.name(), row.getCreatedAt());
    }
}
