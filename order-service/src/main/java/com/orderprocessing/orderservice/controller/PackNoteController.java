package com.orderprocessing.orderservice.controller;

import com.orderprocessing.orderservice.dto.PackNoteRequest;
import com.orderprocessing.orderservice.dto.PackNoteResponse;
import com.orderprocessing.orderservice.service.PackNoteService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders/warehouse/pack-notes")
@PreAuthorize("hasRole('WAREHOUSE')")
public class PackNoteController {
    private final PackNoteService notes;

    public PackNoteController(PackNoteService notes) {
        this.notes = notes;
    }

    @GetMapping
    public List<PackNoteResponse> list() {
        return notes.list();
    }

    @PostMapping
    public PackNoteResponse store(@RequestBody PackNoteRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("That order was not found.");
        }
        return notes.store(request.orderId(), request.note());
    }
}
