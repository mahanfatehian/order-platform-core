package com.orderprocessing.orderservice.controller;

import com.orderprocessing.orderservice.dto.CheckoutSheetRequest;
import com.orderprocessing.orderservice.dto.CheckoutSheetResponse;
import com.orderprocessing.orderservice.service.CheckoutSheetService;
import jakarta.validation.Valid;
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
@RequestMapping("/api/orders/me/checkout-sheets")
public class CheckoutSheetController {
    private final CheckoutSheetService sheets;

    public CheckoutSheetController(CheckoutSheetService sheets) {
        this.sheets = sheets;
    }

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public CheckoutSheetResponse save(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody CheckoutSheetRequest request) {
        return sheets.save(userId(jwt), request);
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public List<CheckoutSheetResponse> mine(@AuthenticationPrincipal Jwt jwt) {
        return sheets.mine(userId(jwt));
    }

    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getClaimAsString("userId"));
    }
}
