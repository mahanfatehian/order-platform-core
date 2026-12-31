package com.orderprocessing.orderservice.controller;

import com.orderprocessing.orderservice.dto.GiftNoteRequest;
import com.orderprocessing.orderservice.dto.GiftNoteResponse;
import com.orderprocessing.orderservice.service.GiftNoteService;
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
public class GiftNoteController {
    private final GiftNoteService notes;

    public GiftNoteController(GiftNoteService notes) {
        this.notes = notes;
    }

    @PostMapping("/me/gift-notes")
    @PreAuthorize("hasRole('USER')")
    public GiftNoteResponse store(@AuthenticationPrincipal Jwt jwt, @RequestBody GiftNoteRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("That order was not found.");
        }
        return notes.store(userId(jwt), request.orderId(), request.note());
    }

    @GetMapping("/me/gift-notes")
    @PreAuthorize("hasRole('USER')")
    public List<GiftNoteResponse> mine(@AuthenticationPrincipal Jwt jwt) {
        return notes.mine(userId(jwt));
    }

    @GetMapping("/admin/gift-notes")
    @PreAuthorize("hasRole('ADMIN')")
    public List<GiftNoteResponse> queue() {
        return notes.queue();
    }

    private static UUID userId(Jwt jwt) {
        if (jwt == null || jwt.getClaimAsString("userId") == null) {
            throw new IllegalArgumentException("A gift note is stored only by the customer who owns the order.");
        }
        return UUID.fromString(jwt.getClaimAsString("userId"));
    }
}
