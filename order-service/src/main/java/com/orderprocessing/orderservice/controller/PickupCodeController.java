package com.orderprocessing.orderservice.controller;

import com.orderprocessing.orderservice.dto.PickupCodeRequest;
import com.orderprocessing.orderservice.dto.PickupCodeResponse;
import com.orderprocessing.orderservice.service.PickupCodeService;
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
public class PickupCodeController {
    private final PickupCodeService codes;

    public PickupCodeController(PickupCodeService codes) {
        this.codes = codes;
    }

    @PostMapping("/warehouse/pickup-codes")
    @PreAuthorize("hasRole('WAREHOUSE')")
    public PickupCodeResponse store(@RequestBody PickupCodeRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("That order was not found.");
        }
        return codes.store(request.orderId(), request.code());
    }

    @GetMapping("/warehouse/pickup-codes")
    @PreAuthorize("hasRole('WAREHOUSE')")
    public List<PickupCodeResponse> list() {
        return codes.list();
    }

    @GetMapping("/me/pickup-codes")
    @PreAuthorize("hasRole('USER')")
    public List<PickupCodeResponse> mine(@AuthenticationPrincipal Jwt jwt) {
        if (jwt == null || jwt.getClaimAsString("userId") == null) {
            return List.of();
        }
        return codes.mine(UUID.fromString(jwt.getClaimAsString("userId")));
    }
}
