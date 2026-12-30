package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.ShiftNoteResponse;
import com.orderprocessing.orderservice.model.ShiftNoteRecord;
import com.orderprocessing.orderservice.repository.ShiftNoteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShiftNoteServiceTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 30);
    private static final Clock CLOCK = Clock.fixed(TODAY.atStartOfDay().toInstant(ZoneOffset.UTC), ZoneOffset.UTC);

    @Mock private ShiftNoteRepository notes;

    private ShiftNoteService service() {
        return new ShiftNoteService(notes, CLOCK);
    }

    @Test
    void aFutureDateWritesNothing() {
        assertThatThrownBy(() -> service().store(TODAY.plusDays(1), "Left the cage open"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shift note is for today or a day already worked");
        verify(notes, never()).save(any());
    }

    @Test
    void theSameNoteWritesNothing() {
        ShiftNoteRecord existing = row(TODAY, "Left the cage open");
        when(notes.findById(TODAY)).thenReturn(Optional.of(existing));

        ShiftNoteResponse response = service().store(TODAY, "  Left the cage open  ");

        assertThat(response.note()).isEqualTo("Left the cage open");
        verify(notes, never()).save(any());
    }

    @Test
    void aDifferentNoteForThatDateIsRefused() {
        when(notes.findById(TODAY)).thenReturn(Optional.of(row(TODAY, "Left the cage open")));

        assertThatThrownBy(() -> service().store(TODAY, "A different handover"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shift note is stored once for that date.");
        verify(notes, never()).save(any());
    }

    @Test
    void aWorkedDayStoresTheNote() {
        when(notes.findById(TODAY)).thenReturn(Optional.empty());

        ShiftNoteResponse response = service().store(TODAY, "  Left the cage open  ");

        ArgumentCaptor<ShiftNoteRecord> saved = ArgumentCaptor.forClass(ShiftNoteRecord.class);
        verify(notes).save(saved.capture());
        assertThat(saved.getValue().getNote()).isEqualTo("Left the cage open");
        assertThat(saved.getValue().getNoteDate()).isEqualTo(TODAY);
        assertThat(response.date()).isEqualTo(TODAY);
    }

    @Test
    void readingDoesNotSave() {
        when(notes.findAllByOrderByNoteDateDesc()).thenReturn(List.of(row(TODAY, "Left the cage open")));

        assertThat(service().list()).extracting(ShiftNoteResponse::note).containsExactly("Left the cage open");
        verify(notes, never()).save(any());
    }

    private static ShiftNoteRecord row(LocalDate date, String note) {
        ShiftNoteRecord row = new ShiftNoteRecord();
        row.setNoteDate(date);
        row.setNote(note);
        row.setCreatedAt(Instant.parse("2026-12-30T08:00:00Z"));
        return row;
    }
}
