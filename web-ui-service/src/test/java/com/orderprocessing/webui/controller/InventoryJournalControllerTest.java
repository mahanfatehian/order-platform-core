package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.PageResponse;
import com.orderprocessing.webui.dto.StockReceiptView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.ExtendedModelMap;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventoryJournalControllerTest {
    @Mock AuthenticatedPlatformClient client;
    @InjectMocks InventoryJournalController controller;

    @Test
    void thePageListsReceiptsNewestFirstAndDoesNotEditStock() {
        StockReceiptView newer = receipt(Instant.parse("2026-11-02T00:00:00Z"), 5);
        StockReceiptView older = receipt(Instant.parse("2026-11-01T00:00:00Z"), 2);
        when(client.stockReceipts(0, 20)).thenReturn(new PageResponse<>(List.of(newer, older), 0, 20, 2, 1, true, true));
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(controller.receipts(0, model)).isEqualTo("admin/inventory/receipts");

        @SuppressWarnings("unchecked")
        PageResponse<StockReceiptView> page = (PageResponse<StockReceiptView>) model.get("receipts");
        assertThat(page.content()).extracting(StockReceiptView::createdAt)
                .containsExactly(newer.createdAt(), older.createdAt());
        assertThat(page.content()).extracting(StockReceiptView::productId)
                .containsExactly(newer.productId(), older.productId());
        assertThat(page.content()).extracting(StockReceiptView::quantity).containsExactly(5, 2);
        assertThat(page.content()).extracting(StockReceiptView::reason).containsExactly("second crate", "opening crate");
        verify(client, never()).receiveStock(any(), anyInt(), any(), any());
        verify(client, never()).updateInventory(any(), anyInt());
        assertThat(InventoryJournalController.class.getAnnotation(PreAuthorize.class).value())
                .isEqualTo("hasRole('ADMIN')");
    }

    private static StockReceiptView receipt(Instant createdAt, int quantity) {
        return new StockReceiptView(UUID.randomUUID(), UUID.randomUUID(), quantity,
                quantity == 5 ? "second crate" : "opening crate", "key", createdAt);
    }
}
