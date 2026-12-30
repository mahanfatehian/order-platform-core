package com.orderprocessing.orderservice.controller;

import com.orderprocessing.orderservice.dto.DamageReportRequest;
import com.orderprocessing.orderservice.dto.DamageReportResponse;
import com.orderprocessing.orderservice.service.DamageReportService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class DamageReportController {
    private final DamageReportService reports;

    public DamageReportController(DamageReportService reports) {
        this.reports = reports;
    }

    @PostMapping("/me/damage-reports")
    @PreAuthorize("hasRole('USER')")
    public DamageReportResponse report(@AuthenticationPrincipal Jwt jwt, @RequestBody DamageReportRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("That order was not found.");
        }
        return reports.report(userId(jwt), request.orderId(), request.reason());
    }

    @GetMapping("/me/damage-reports")
    @PreAuthorize("hasRole('USER')")
    public List<DamageReportResponse> mine(@AuthenticationPrincipal Jwt jwt) {
        return reports.mine(userId(jwt));
    }

    @GetMapping("/admin/damage-reports")
    @PreAuthorize("hasRole('ADMIN')")
    public List<DamageReportResponse> queue() {
        return reports.queue();
    }

    private static UUID userId(Jwt jwt) {
        if (jwt == null || jwt.getClaimAsString("userId") == null) {
            throw new IllegalArgumentException("A damage report is filed only by the customer who owns the order.");
        }
        return UUID.fromString(jwt.getClaimAsString("userId"));
    }
}
