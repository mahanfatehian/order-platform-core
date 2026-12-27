package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.CheckoutSheetLineRequest;
import com.orderprocessing.orderservice.dto.CheckoutSheetRequest;
import com.orderprocessing.orderservice.dto.CheckoutSheetResponse;
import com.orderprocessing.orderservice.model.CheckoutSheetLineRecord;
import com.orderprocessing.orderservice.model.CheckoutSheetRecord;
import com.orderprocessing.orderservice.repository.CheckoutSheetLineRepository;
import com.orderprocessing.orderservice.repository.CheckoutSheetRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CheckoutSheetServiceTest {
    private final CheckoutSheetRepository sheets = mock(CheckoutSheetRepository.class);
    private final CheckoutSheetLineRepository lines = mock(CheckoutSheetLineRepository.class);
    private final CheckoutSheetService service = new CheckoutSheetService(sheets, lines);
    private final List<CheckoutSheetRecord> saved = new ArrayList<>();

    @Test
    void savingASheetDoesNotClaimTheOrderWasPlaced() {
        when(sheets.save(any())).thenAnswer(invocation -> {
            saved.add(invocation.getArgument(0));
            return invocation.getArgument(0);
        });
        when(lines.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        CheckoutSheetResponse response = service.save(UUID.randomUUID(), request(10_000L, true));
        assertThat(response.mayPlace()).isTrue();
        assertThat(response.chargedRials()).isEqualTo(10_000L);
        assertThat(response.text()).contains("Nothing has been charged yet");
        assertThat(saved).hasSize(1);
    }

    @Test
    void aSheetUnderTheMinimumIsStoredAsNotPlaceable() {
        when(sheets.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(lines.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        CheckoutSheetRequest under = new CheckoutSheetRequest(List.of(line()), 0, 100_000L, true, 50_000L, 0, 0);
        assertThat(service.save(UUID.randomUUID(), under).mayPlace()).isFalse();
    }

    @Test
    void readingHistoryUsesTheStoredNumbers() {
        CheckoutSheetRecord record = new CheckoutSheetRecord();
        record.setId(UUID.randomUUID());
        record.setGoodsRials(10_000L);
        record.setRateBps(0);
        record.setTaxRials(0L);
        record.setChargedRials(10_000L);
        record.setShortfallRials(0L);
        record.setMinimumRials(0L);
        record.setShopOpen(true);
        record.setMayPlace(true);
        record.setProblems("");
        record.setNotes("Prices are rials. Sign in is required. There is no guest checkout.");
        when(sheets.findTop20ByUserIdOrderByCreatedAtDesc(any())).thenReturn(List.of(record));
        when(lines.findBySheetId(record.getId())).thenReturn(List.of(storedLine(record.getId())));
        CheckoutSheetResponse response = service.mine(UUID.randomUUID()).get(0);
        assertThat(response.chargedRials()).isEqualTo(10_000L);
        assertThat(response.lines()).hasSize(1);
        assertThat(response.text()).contains("10,000 rials");
    }

    private static CheckoutSheetRequest request(long unit, boolean pictured) {
        return new CheckoutSheetRequest(List.of(line(unit, pictured)), 0, 100_000L, true, 0, 0, 0);
    }

    private static CheckoutSheetLineRequest line() {
        return line(10_000L, true);
    }

    private static CheckoutSheetLineRequest line(long unit, boolean pictured) {
        return new CheckoutSheetLineRequest(UUID.randomUUID(), "Lamp", unit, 1, 5, true, pictured);
    }

    private static CheckoutSheetLineRecord storedLine(UUID sheetId) {
        CheckoutSheetLineRecord row = new CheckoutSheetLineRecord();
        row.setSheetId(sheetId);
        row.setProductId(UUID.randomUUID());
        row.setName("Lamp");
        row.setQuantity(1);
        row.setLineRials(10_000L);
        row.setProblems("");
        return row;
    }
}
