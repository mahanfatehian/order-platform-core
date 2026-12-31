package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.PickupCodeResponse;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.model.PickupCodeRecord;
import com.orderprocessing.orderservice.repository.OrderRepository;
import com.orderprocessing.orderservice.repository.PickupCodeRepository;
import com.orderprocessing.orderservice.shop.PickupCode;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Stores a pickup code for a packaged order. Status and money are only read.
 */
@Service
public class PickupCodeService {
    private final OrderRepository orders;
    private final PickupCodeRepository codes;

    public PickupCodeService(OrderRepository orders, PickupCodeRepository codes) {
        this.orders = orders;
        this.codes = codes;
    }

    @Transactional
    public PickupCodeResponse store(UUID orderId, String code) {
        Order order = requireOrder(orderId);
        if (!PickupCode.canStore(order.getStatus())) {
            throw new IllegalArgumentException("A pickup code is stored only while the order is packaged.");
        }
        String cleaned = PickupCode.clean(code);
        Optional<PickupCodeRecord> existing = codes.findById(orderId);
        if (existing.isPresent()) {
            if (cleaned.equals(existing.get().getCode())) {
                return toResponse(existing.get(), order.getStatus());
            }
            throw new IllegalArgumentException("A pickup code is stored once.");
        }
        PickupCodeRecord row = new PickupCodeRecord();
        row.setOrderId(orderId);
        row.setCode(cleaned);
        row.setCreatedAt(Instant.now());
        codes.save(row);
        return toResponse(row, order.getStatus());
    }

    @Transactional(readOnly = true)
    public List<PickupCodeResponse> list() {
        return map(codes.findAllByOrderByCreatedAtDescOrderIdAsc(), null);
    }

    @Transactional(readOnly = true)
    public List<PickupCodeResponse> mine(UUID customerId) {
        if (customerId == null) {
            return List.of();
        }
        return map(codes.findAllByOrderByCreatedAtDescOrderIdAsc(), customerId);
    }

    private List<PickupCodeResponse> map(List<PickupCodeRecord> rows, UUID customerId) {
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<PickupCodeResponse> result = new ArrayList<>();
        for (PickupCodeRecord row : rows) {
            orders.findById(row.getOrderId()).ifPresent(order -> {
                if (customerId == null || customerId.equals(order.getUserId())) {
                    result.add(toResponse(row, order.getStatus()));
                }
            });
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

    private static PickupCodeResponse toResponse(PickupCodeRecord row, Order.Status status) {
        return new PickupCodeResponse(row.getOrderId(), row.getCode(),
                status == null ? "" : status.name(), row.getCreatedAt());
    }
}
