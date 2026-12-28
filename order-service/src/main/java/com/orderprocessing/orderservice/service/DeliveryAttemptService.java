package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.DeliveryAttemptResponse;
import com.orderprocessing.orderservice.model.DeliveryAttemptRecord;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.repository.DeliveryAttemptRepository;
import com.orderprocessing.orderservice.repository.OrderRepository;
import com.orderprocessing.orderservice.shop.DeliveryAttempt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Records why a shipped order was not handed over. Recording never changes status and never charges.
 */
@Service
public class DeliveryAttemptService {
    private final OrderRepository orders;
    private final DeliveryAttemptRepository attempts;

    public DeliveryAttemptService(OrderRepository orders, DeliveryAttemptRepository attempts) {
        this.orders = orders;
        this.attempts = attempts;
    }

    @Transactional
    public DeliveryAttemptResponse record(UUID orderId, String reason) {
        Order order = requireOrder(orderId);
        if (!DeliveryAttempt.canRecord(order.getStatus())) {
            throw new IllegalArgumentException("A delivery attempt is recorded only while the order is shipped.");
        }
        int already = attempts.countByOrderId(orderId);
        if (!DeliveryAttempt.roomForAnother(already)) {
            throw new IllegalArgumentException("A shipped order keeps at most three delivery attempts.");
        }
        String cleaned = DeliveryAttempt.clean(reason);
        DeliveryAttemptRecord row = new DeliveryAttemptRecord();
        row.setId(UUID.randomUUID());
        row.setOrderId(orderId);
        row.setReason(cleaned);
        row.setCreatedAt(Instant.now());
        attempts.save(row);
        return toResponse(row, order.getStatus());
    }

    @Transactional(readOnly = true)
    public List<DeliveryAttemptResponse> list() {
        List<DeliveryAttemptRecord> rows = attempts.findAllByOrderByCreatedAtAscIdAsc();
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<DeliveryAttemptResponse> result = new ArrayList<>();
        for (DeliveryAttemptRecord row : rows) {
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

    private static DeliveryAttemptResponse toResponse(DeliveryAttemptRecord row, Order.Status status) {
        return new DeliveryAttemptResponse(row.getId(), row.getOrderId(), row.getReason(),
                status == null ? "" : status.name(), row.getCreatedAt());
    }
}
