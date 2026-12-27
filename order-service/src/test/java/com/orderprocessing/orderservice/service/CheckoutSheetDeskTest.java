package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.CheckoutSheetResponse;
import com.orderprocessing.orderservice.model.CheckoutSheetLineRecord;
import com.orderprocessing.orderservice.model.CheckoutSheetRecord;
import com.orderprocessing.orderservice.repository.CheckoutSheetLineRepository;
import com.orderprocessing.orderservice.repository.CheckoutSheetRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CheckoutSheetDeskTest {
    private final CheckoutSheetRepository sheets = mock(CheckoutSheetRepository.class);
    private final CheckoutSheetLineRepository lines = mock(CheckoutSheetLineRepository.class);
    private final CheckoutSheetService service = new CheckoutSheetService(sheets, lines);

    @Test
    void adminQueueReturnsStoredSheetsWithoutCharging() {
        CheckoutSheetRecord record = storedSheet();
        when(sheets.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of(record));
        when(lines.findBySheetId(record.getId())).thenReturn(List.of(storedLine(record.getId())));

        List<CheckoutSheetResponse> queue = service.adminQueue();

        assertThat(queue).hasSize(1);
        CheckoutSheetResponse response = queue.getFirst();
        assertThat(response.id()).isEqualTo(record.getId());
        assertThat(response.goodsRials()).isEqualTo(10_000L);
        assertThat(response.taxRials()).isEqualTo(900L);
        assertThat(response.chargedRials()).isEqualTo(10_900L);
        assertThat(response.mayPlace()).isTrue();
        assertThat(response.courierNote()).isEqualTo("Ring the bell");
        assertThat(response.lines()).hasSize(1);
        assertThat(response.text()).contains("rials").doesNotContain("$");
        verify(sheets, never()).save(any());
        verify(lines, never()).save(any());
    }

    @Test
    void anEmptyQueueHasNoSheets() {
        when(sheets.findTop50ByOrderByCreatedAtDesc()).thenReturn(List.of());

        assertThat(service.adminQueue()).isEmpty();
        verify(sheets, never()).save(any());
        verify(lines, never()).save(any());
    }

    private static CheckoutSheetRecord storedSheet() {
        CheckoutSheetRecord record = new CheckoutSheetRecord();
        record.setId(UUID.randomUUID());
        record.setUserId(UUID.randomUUID());
        record.setGoodsRials(10_000L);
        record.setRateBps(900);
        record.setTaxRials(900L);
        record.setChargedRials(10_900L);
        record.setShortfallRials(0L);
        record.setMinimumRials(0L);
        record.setShopOpen(true);
        record.setMayPlace(true);
        record.setProblems("");
        record.setNotes("Prices are rials. Sign in is required. There is no guest checkout.");
        record.setCreatedAt(Instant.parse("2026-12-27T08:00:00Z"));
        record.setCourierNote("Ring the bell");
        return record;
    }

    private static CheckoutSheetLineRecord storedLine(UUID sheetId) {
        CheckoutSheetLineRecord row = new CheckoutSheetLineRecord();
        row.setId(UUID.randomUUID());
        row.setSheetId(sheetId);
        row.setProductId(UUID.randomUUID());
        row.setName("Lamp");
        row.setQuantity(1);
        row.setLineRials(10_000L);
        row.setProblems("");
        return row;
    }
}
