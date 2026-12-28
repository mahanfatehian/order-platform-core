package com.orderprocessing.orderservice.controller;

import com.orderprocessing.orderservice.dto.DeliveryAttemptRequest;
import com.orderprocessing.orderservice.dto.DeliveryAttemptResponse;
import com.orderprocessing.orderservice.service.DeliveryAttemptService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders/delivery/attempts")
@PreAuthorize("hasRole('DELIVERY')")
public class DeliveryAttemptController {
    private final DeliveryAttemptService attempts;

    public DeliveryAttemptController(DeliveryAttemptService attempts) {
        this.attempts = attempts;
    }

    @GetMapping
    public List<DeliveryAttemptResponse> list() {
        return attempts.list();
    }

    @PostMapping
    public DeliveryAttemptResponse record(@RequestBody DeliveryAttemptRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("That order was not found.");
        }
        return attempts.record(request.orderId(), request.reason());
    }
}
