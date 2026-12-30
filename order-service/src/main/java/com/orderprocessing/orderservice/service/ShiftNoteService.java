package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.ShiftNoteResponse;
import com.orderprocessing.orderservice.model.ShiftNoteRecord;
import com.orderprocessing.orderservice.repository.ShiftNoteRepository;
import com.orderprocessing.orderservice.shop.ShiftNote;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

/**
 * Stores one warehouse handover for a worked day. Orders and the wallet are not in this service.
 */
@Service
public class ShiftNoteService {
    static final ZoneId TEHRAN = ZoneId.of("Asia/Tehran");
    private final ShiftNoteRepository notes;
    private final Clock clock;

    public ShiftNoteService(ShiftNoteRepository notes) {
        this(notes, Clock.system(TEHRAN));
    }

    ShiftNoteService(ShiftNoteRepository notes, Clock clock) {
        this.notes = notes;
        this.clock = clock;
    }

    @Transactional
    public ShiftNoteResponse store(LocalDate date, String text) {
        LocalDate cleanedDate = ShiftNote.cleanDate(date, LocalDate.now(clock));
        String cleaned = ShiftNote.clean(text);
        Optional<ShiftNoteRecord> existing = notes.findById(cleanedDate);
        if (existing.isPresent()) {
            if (cleaned.equals(existing.get().getNote())) {
                return toResponse(existing.get());
            }
            throw new IllegalArgumentException("A shift note is stored once for that date.");
        }
        ShiftNoteRecord row = new ShiftNoteRecord();
        row.setNoteDate(cleanedDate);
        row.setNote(cleaned);
        row.setCreatedAt(Instant.now(clock));
        notes.save(row);
        return toResponse(row);
    }

    @Transactional(readOnly = true)
    public List<ShiftNoteResponse> list() {
        List<ShiftNoteRecord> rows = notes.findAllByOrderByNoteDateDesc();
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        return rows.stream().map(ShiftNoteService::toResponse).toList();
    }

    private static ShiftNoteResponse toResponse(ShiftNoteRecord row) {
        return new ShiftNoteResponse(row.getNoteDate(), row.getNote(), row.getCreatedAt());
    }
}
