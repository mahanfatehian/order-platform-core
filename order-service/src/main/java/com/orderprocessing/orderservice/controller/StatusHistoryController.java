package com.orderprocessing.orderservice.controller;

import com.orderprocessing.orderservice.service.StatusHistoryPage;
import com.orderprocessing.orderservice.service.StatusHistoryService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/status-history")
public class StatusHistoryController {
    private final StatusHistoryService history;

    public StatusHistoryController(StatusHistoryService history) {
        this.history = history;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public StatusHistoryPage latest() {
        return history.latest();
    }
}
