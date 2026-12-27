package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.PriceChangeResponse;
import com.orderprocessing.storeservice.model.PriceChange;
import com.orderprocessing.storeservice.repository.PriceChangeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PriceJournalServiceTest {
    @Mock private PriceChangeRepository changes;

    @Test
    void listsRecordedChangesNewestFirstAndDoesNotWrite() {
        UUID productId = UUID.randomUUID();
        Instant older = Instant.parse("2026-12-26T10:00:00Z");
        Instant newer = Instant.parse("2026-12-27T10:00:00Z");
        PriceChange second = change(productId, "39.90", "49.90", newer);
        PriceChange first = change(productId, "29.90", "39.90", older);
        when(changes.findAllByOrderByChangedAtDescIdDesc()).thenReturn(List.of(second, first));

        List<PriceChangeResponse> rows = new PriceJournalService(changes).list();

        assertThat(rows).extracting(PriceChangeResponse::changedAt).containsExactly(newer, older);
        assertThat(rows.get(0).oldPrice()).isEqualByComparingTo("39.90");
        assertThat(rows.get(0).newPrice()).isEqualByComparingTo("49.90");
        assertThat(rows.get(0).productId()).isEqualTo(productId);
        verify(changes, never()).save(any());
        verify(changes, never()).delete(any());
    }

    private PriceChange change(UUID productId, String oldPrice, String newPrice, Instant at) {
        PriceChange row = new PriceChange();
        row.setId(UUID.randomUUID());
        row.setProductId(productId);
        row.setOldPrice(new BigDecimal(oldPrice));
        row.setNewPrice(new BigDecimal(newPrice));
        row.setChangedAt(at);
        return row;
    }
}
