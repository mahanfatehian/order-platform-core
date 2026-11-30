package com.orderprocessing.storeservice.controller;

import com.orderprocessing.storeservice.dto.PageResponse;
import com.orderprocessing.storeservice.dto.StockReceiptResponse;
import com.orderprocessing.storeservice.model.Inventory;
import com.orderprocessing.storeservice.service.CategoryService;
import com.orderprocessing.storeservice.service.InventoryService;
import com.orderprocessing.storeservice.service.ProductPictureService;
import com.orderprocessing.storeservice.service.ProductService;
import com.orderprocessing.storeservice.service.StockReceiptJournal;
import com.orderprocessing.storeservice.service.StockReceiptService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminReceiptJournalTest {
    @Mock ProductService productService;
    @Mock InventoryService inventoryService;
    @Mock CategoryService categoryService;
    @Mock ProductPictureService pictureService;
    @Mock StockReceiptService stockReceiptService;
    @Mock StockReceiptJournal stockReceiptJournal;
    @InjectMocks AdminStoreController controller;

    @Test
    void theJournalEndpointDoesNotReceiveStockOrEditInventory() {
        Inventory stock = new Inventory();
        stock.setQuantity(9);
        stock.setReservedQuantity(2);
        StockReceiptResponse row = new StockReceiptResponse(UUID.randomUUID(), UUID.randomUUID(), 3,
                "crate", "key", Instant.parse("2026-11-02T00:00:00Z"));
        when(stockReceiptJournal.list(0, 20)).thenReturn(new PageResponse<>(List.of(row), 0, 20, 1, 1, true, true));

        PageResponse<StockReceiptResponse> page = controller.receipts(0, 20);

        assertThat(page.content()).containsExactly(row);
        assertThat(stock.getQuantity()).isEqualTo(9);
        assertThat(stock.getReservedQuantity()).isEqualTo(2);
        verify(stockReceiptJournal).list(0, 20);
        verifyNoInteractions(stockReceiptService);
        verifyNoInteractions(inventoryService);
        assertThat(AdminStoreController.class.getAnnotation(PreAuthorize.class).value())
                .isEqualTo("hasRole('ADMIN')");
    }
}
