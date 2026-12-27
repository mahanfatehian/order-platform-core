package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.CheckoutSheetLineRequest;
import com.orderprocessing.orderservice.dto.CheckoutSheetRequest;
import com.orderprocessing.orderservice.dto.CheckoutSheetResponse;
import com.orderprocessing.orderservice.model.CheckoutSheetRecord;
import com.orderprocessing.orderservice.repository.CheckoutSheetLineRepository;
import com.orderprocessing.orderservice.repository.CheckoutSheetRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CourierNoteSheetTest {
    private final CheckoutSheetRepository sheets = mock(CheckoutSheetRepository.class);
    private final CheckoutSheetLineRepository lines = mock(CheckoutSheetLineRepository.class);
    private final CheckoutSheetService service = new CheckoutSheetService(sheets, lines);

    @Test
    void aStoredSheetKeepsTheTidiedNoteAndTheSameCharge() {
        List<CheckoutSheetRecord> saved = new ArrayList<>();
        when(sheets.save(any())).thenAnswer(invocation -> {
            saved.add(invocation.getArgument(0));
            return invocation.getArgument(0);
        });
        when(lines.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        CheckoutSheetResponse response = service.save(UUID.randomUUID(), request("  Ring\nbell\t twice  "));

        assertThat(response.courierNote()).isEqualTo("Ring bell twice");
        assertThat(response.chargedRials()).isEqualTo(10_000L);
        assertThat(saved).hasSize(1);
        assertThat(saved.getFirst().getCourierNote()).isEqualTo("Ring bell twice");
    }

    @Test
    void aRefusedNoteSavesNothing() {
        CheckoutSheetRequest card = request("Card 4111 1111 1111 1111");
        assertThatThrownBy(() -> service.save(UUID.randomUUID(), card))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A courier note cannot store a card number");
        verify(sheets, never()).save(any());
        verify(lines, never()).save(any());
    }

    private static CheckoutSheetRequest request(String note) {
        CheckoutSheetLineRequest line = new CheckoutSheetLineRequest(UUID.randomUUID(), "Lamp", 10_000L, 1, 5, true, true);
        return new CheckoutSheetRequest(List.of(line), 0, 100_000L, true, 0, 0, 0, note);
    }
}
