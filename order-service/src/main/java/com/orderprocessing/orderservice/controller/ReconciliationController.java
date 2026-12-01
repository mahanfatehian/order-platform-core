package com.orderprocessing.orderservice.controller;

import com.orderprocessing.orderservice.dto.ReconciliationReport;
import com.orderprocessing.orderservice.service.OrderService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/reconciliation")
public class ReconciliationController {
    private final OrderService orders;
    private final Duration timeout;
    private final int batchSize;

    public ReconciliationController(OrderService orders,
                                    @Value("${saga.pending-timeout:PT10M}") Duration timeout,
                                    @Value("${saga.reconciliation.batch-size:50}") int batchSize) {
        this.orders = orders;
        this.timeout = timeout;
        this.batchSize = Math.max(1, batchSize);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ReconciliationReport inspect() {
        return new ReconciliationReport(orders.inspectOpenWalletHolds(cutoff(), batchSize));
    }

    @PostMapping("/run")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Integer> run() {
        return Map.of("acted", orders.reconcileOpenWalletHolds(cutoff(), batchSize));
    }

    private Instant cutoff() {
        return Instant.now().minus(timeout);
    }
}
