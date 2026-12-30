package com.orderprocessing.orderservice.controller;

import com.orderprocessing.orderservice.dto.ShiftNoteRequest;
import com.orderprocessing.orderservice.dto.ShiftNoteResponse;
import com.orderprocessing.orderservice.service.ShiftNoteService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders/warehouse/shift-notes")
@PreAuthorize("hasRole('WAREHOUSE')")
public class ShiftNoteController {
    private final ShiftNoteService notes;

    public ShiftNoteController(ShiftNoteService notes) {
        this.notes = notes;
    }

    @GetMapping
    public List<ShiftNoteResponse> list() {
        return notes.list();
    }

    @PostMapping
    public ShiftNoteResponse store(@RequestBody ShiftNoteRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("A shift note needs a date");
        }
        return notes.store(request.date(), request.note());
    }
}
