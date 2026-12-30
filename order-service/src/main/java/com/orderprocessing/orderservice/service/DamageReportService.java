package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.DamageReportResponse;
import com.orderprocessing.orderservice.model.DamageReportRecord;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.repository.DamageReportRepository;
import com.orderprocessing.orderservice.repository.OrderRepository;
import com.orderprocessing.orderservice.shop.DamageReport;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Records that a delivered order arrived damaged. Status and money are only read.
 */
@Service
public class DamageReportService {
    private final OrderRepository orders;
    private final DamageReportRepository reports;

    public DamageReportService(OrderRepository orders, DamageReportRepository reports) {
        this.orders = orders;
        this.reports = reports;
    }

    @Transactional
    public DamageReportResponse report(UUID customerId, UUID orderId, String reason) {
        Order order = requireOrder(orderId);
        if (customerId == null || !customerId.equals(order.getUserId())) {
            throw new IllegalArgumentException("A damage report is filed only by the customer who owns the order.");
        }
        if (!DamageReport.canReport(order.getStatus())) {
            throw new IllegalArgumentException("A damage report is filed only after delivery.");
        }
        String cleaned = DamageReport.clean(reason);
        Optional<DamageReportRecord> existing = reports.findByOrderId(orderId);
        if (existing.isPresent()) {
            if (cleaned.equals(existing.get().getReason())) {
                return toResponse(existing.get(), order.getStatus());
            }
            throw new IllegalArgumentException("A damage report is filed once.");
        }
        DamageReportRecord row = new DamageReportRecord();
        row.setId(UUID.randomUUID());
        row.setOrderId(orderId);
        row.setCustomerId(customerId);
        row.setReason(cleaned);
        row.setCreatedAt(Instant.now());
        reports.save(row);
        return toResponse(row, order.getStatus());
    }

    @Transactional(readOnly = true)
    public List<DamageReportResponse> mine(UUID customerId) {
        if (customerId == null) {
            return List.of();
        }
        return map(reports.findAllByCustomerIdOrderByCreatedAtAscIdAsc(customerId));
    }

    @Transactional(readOnly = true)
    public List<DamageReportResponse> queue() {
        return map(reports.findAllByOrderByCreatedAtAscIdAsc());
    }

    private List<DamageReportResponse> map(List<DamageReportRecord> rows) {
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        List<DamageReportResponse> result = new ArrayList<>();
        for (DamageReportRecord row : rows) {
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

    private static DamageReportResponse toResponse(DamageReportRecord row, Order.Status status) {
        return new DamageReportResponse(row.getId(), row.getOrderId(), row.getCustomerId(), row.getReason(),
                status == null ? "" : status.name(), row.getCreatedAt());
    }
}
