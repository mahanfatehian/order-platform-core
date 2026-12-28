package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.RestockWatchResponse;
import com.orderprocessing.storeservice.model.Inventory;
import com.orderprocessing.storeservice.model.Product;
import com.orderprocessing.storeservice.model.RestockWatchRecord;
import com.orderprocessing.storeservice.repository.InventoryRepository;
import com.orderprocessing.storeservice.repository.ProductPictureRepository;
import com.orderprocessing.storeservice.repository.ProductRepository;
import com.orderprocessing.storeservice.repository.RestockWatchRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestockWatchServiceTest {
    @Mock private ProductRepository products;
    @Mock private ProductPictureRepository pictures;
    @Mock private InventoryRepository inventory;
    @Mock private RestockWatchRepository watches;

    private RestockWatchService service() {
        return new RestockWatchService(products, pictures, inventory, watches);
    }

    @Test
    void aMissingProductDoesNotWriteAWatch() {
        UUID userId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        when(products.findById(productId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service().watch(userId, productId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("That product was not found.");
        verify(watches, never()).save(any());
        verifyNoInteractions(pictures);
        verifyNoInteractions(inventory);
    }

    @Test
    void anAvailableProductDoesNotWriteAWatchOrReceiveStock() {
        UUID userId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        when(products.findById(productId)).thenReturn(Optional.of(product(productId, true)));
        when(pictures.existsByProductId(productId)).thenReturn(true);
        when(inventory.findById(productId)).thenReturn(Optional.of(stock(productId, 3, 0)));

        assertThatThrownBy(() -> service().watch(userId, productId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A product that can be bought is not a restock watch.");
        verify(watches, never()).save(any());
        verify(inventory, never()).save(any());
    }

    @Test
    void aSecondWatchDoesNotSaveAgain() {
        UUID userId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-12-28T06:00:00Z");
        when(products.findById(productId)).thenReturn(Optional.of(product(productId, true)));
        when(pictures.existsByProductId(productId)).thenReturn(true);
        when(inventory.findById(productId)).thenReturn(Optional.of(stock(productId, 0, 0)));
        RestockWatchRecord existing = row(userId, productId, createdAt);
        when(watches.findByUserIdAndProductId(userId, productId)).thenReturn(Optional.of(existing));

        RestockWatchResponse response = service().watch(userId, productId);

        assertThat(response.productId()).isEqualTo(productId);
        assertThat(response.createdAt()).isEqualTo(createdAt);
        assertThat(response.userId()).isNull();
        verify(watches, never()).save(any());
        verify(inventory, never()).save(any());
    }

    @Test
    void aFirstWatchSavesOneRowAndDoesNotReceiveStock() {
        UUID userId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        when(products.findById(productId)).thenReturn(Optional.of(product(productId, true)));
        when(pictures.existsByProductId(productId)).thenReturn(true);
        when(inventory.findById(productId)).thenReturn(Optional.of(stock(productId, 2, 2)));
        when(watches.findByUserIdAndProductId(userId, productId)).thenReturn(Optional.empty());

        RestockWatchResponse response = service().watch(userId, productId);

        ArgumentCaptor<RestockWatchRecord> saved = ArgumentCaptor.forClass(RestockWatchRecord.class);
        verify(watches).save(saved.capture());
        assertThat(saved.getValue().getUserId()).isEqualTo(userId);
        assertThat(saved.getValue().getProductId()).isEqualTo(productId);
        assertThat(response.availableQuantity()).isZero();
        assertThat(response.name()).isEqualTo("Lamp");
        verify(inventory, never()).save(any());
    }

    @Test
    void readingTheQueueDoesNotSaveInventory() {
        UUID userId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        RestockWatchRecord existing = row(userId, productId, Instant.parse("2026-12-28T05:00:00Z"));
        when(watches.findAllByOrderByCreatedAtAscIdAsc()).thenReturn(List.of(existing));
        when(products.findById(productId)).thenReturn(Optional.of(product(productId, true)));
        when(pictures.existsByProductId(productId)).thenReturn(true);
        when(inventory.findById(productId)).thenReturn(Optional.of(stock(productId, 0, 0)));

        List<RestockWatchResponse> queue = service().queue();

        assertThat(queue).hasSize(1);
        assertThat(queue.getFirst().userId()).isEqualTo(userId);
        assertThat(queue.getFirst().availableQuantity()).isZero();
        verify(watches, never()).save(any());
        verify(inventory, never()).save(any());
    }

    private static Product product(UUID id, boolean active) {
        Product product = new Product();
        product.setId(id);
        product.setName("Lamp");
        product.setPrice(new BigDecimal("120000.00"));
        product.setActive(active);
        return product;
    }

    private static Inventory stock(UUID productId, int quantity, int reserved) {
        Inventory row = new Inventory();
        row.setProductId(productId);
        row.setQuantity(quantity);
        row.setReservedQuantity(reserved);
        return row;
    }

    private static RestockWatchRecord row(UUID userId, UUID productId, Instant createdAt) {
        RestockWatchRecord row = new RestockWatchRecord();
        row.setId(UUID.randomUUID());
        row.setUserId(userId);
        row.setProductId(productId);
        row.setCreatedAt(createdAt);
        return row;
    }
}
