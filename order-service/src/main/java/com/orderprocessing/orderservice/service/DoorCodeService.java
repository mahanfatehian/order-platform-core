package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.DoorCodeResponse;
import com.orderprocessing.orderservice.model.DoorCodeRecord;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.repository.DoorCodeRepository;
import com.orderprocessing.orderservice.repository.OrderRepository;
import com.orderprocessing.orderservice.shop.DoorCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Stores one building code on a confirmed order. Status and money are only read.
 */
@Service
public class DoorCodeService {
    private final OrderRepository orders;
    private final DoorCodeRepository codes;

    public DoorCodeService(OrderRepository orders, DoorCodeRepository codes) {
        this.orders = orders;
        this.codes = codes;
    }

    @Transactional
    public DoorCodeResponse store(UUID customerId, UUID orderId, String code) {
        Order order = requireOrder(orderId);
        if (customerId == null || !customerId.equals(order.getUserId())) {
            throw new IllegalArgumentException("A door code is stored only by the customer who owns the order.");
        }
        if (!DoorCode.canStore(order.getStatus())) {
            throw new IllegalArgumentException("A door code is stored only while the order is confirmed.");
        }
        String cleaned = DoorCode.clean(code);
        Optional<DoorCodeRecord> existing = codes.findByOrderId(orderId);
        if (existing.isPresent()) {
            if (cleaned.equals(existing.get().getCode())) {
                return toResponse(existing.get(), order.getStatus());
            }
            throw new IllegalArgumentException("A door code is stored once.");
        }
        DoorCodeRecord row = new DoorCodeRecord();
        row.setId(UUID.randomUUID());
        row.setOrderId(orderId);
        row.setCustomerId(customerId);
        row.setCode(cleaned);
        row.setCreatedAt(Instant.now());
        codes.save(row);
        return toResponse(row, order.getStatus());
    }

    @Transactional(readOnly = true)
    public List<DoorCodeResponse> mine(UUID customerId) {
        if (customerId == null) {
            return List.of();
        }
        return map(codes.findAllByCustomerIdOrderByCreatedAtAscIdAsc(customerId));
    }

    @Transactional(readOnly = true)
    public List<DoorCodeResponse> queue() {
        return map(codes.findAllByOrderByCreatedAtAscIdAsc());
    }

    private List<DoorCodeResponse> map(List<DoorCodeRecord> rows) {
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<DoorCodeResponse> result = new ArrayList<>();
        for (DoorCodeRecord row : rows) {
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

    private static DoorCodeResponse toResponse(DoorCodeRecord row, Order.Status status) {
        return new DoorCodeResponse(row.getId(), row.getOrderId(), row.getCustomerId(), row.getCode(),
                status == null ? "" : status.name(), row.getCreatedAt());
    }
}
