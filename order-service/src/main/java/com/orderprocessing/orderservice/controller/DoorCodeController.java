package com.orderprocessing.orderservice.controller;

import com.orderprocessing.orderservice.dto.DoorCodeRequest;
import com.orderprocessing.orderservice.dto.DoorCodeResponse;
import com.orderprocessing.orderservice.service.DoorCodeService;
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
public class DoorCodeController {
    private final DoorCodeService codes;

    public DoorCodeController(DoorCodeService codes) {
        this.codes = codes;
    }

    @PostMapping("/me/door-codes")
    @PreAuthorize("hasRole('USER')")
    public DoorCodeResponse store(@AuthenticationPrincipal Jwt jwt, @RequestBody DoorCodeRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("That order was not found.");
        }
        return codes.store(userId(jwt), request.orderId(), request.code());
    }

    @GetMapping("/me/door-codes")
    @PreAuthorize("hasRole('USER')")
    public List<DoorCodeResponse> mine(@AuthenticationPrincipal Jwt jwt) {
        return codes.mine(userId(jwt));
    }

    @GetMapping("/delivery/door-codes")
    @PreAuthorize("hasRole('DELIVERY')")
    public List<DoorCodeResponse> queue() {
        return codes.queue();
    }

    private static UUID userId(Jwt jwt) {
        if (jwt == null || jwt.getClaimAsString("userId") == null) {
            throw new IllegalArgumentException("A door code is stored only by the customer who owns the order.");
        }
        return UUID.fromString(jwt.getClaimAsString("userId"));
    }
}
