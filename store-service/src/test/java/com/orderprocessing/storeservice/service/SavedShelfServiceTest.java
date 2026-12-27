package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.SavedProductResponse;
import com.orderprocessing.storeservice.model.Inventory;
import com.orderprocessing.storeservice.model.Product;
import com.orderprocessing.storeservice.model.SavedProduct;
import com.orderprocessing.storeservice.repository.InventoryRepository;
import com.orderprocessing.storeservice.repository.ProductPictureRepository;
import com.orderprocessing.storeservice.repository.ProductRepository;
import com.orderprocessing.storeservice.repository.SavedProductRepository;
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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SavedShelfServiceTest {
    @Mock private ProductRepository productRepository;
    @Mock private ProductPictureRepository pictureRepository;
    @Mock private SavedProductRepository savedProductRepository;
    @Mock private InventoryRepository inventoryRepository;

    private SavedShelfService service() {
        return new SavedShelfService(productRepository, pictureRepository, savedProductRepository,
                inventoryRepository);
    }

    @Test
    void noPictureNeverCallsSavedSave() {
        UUID userId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        when(productRepository.findById(productId)).thenReturn(Optional.of(product(productId, true)));
        when(pictureRepository.existsByProductId(productId)).thenReturn(false);

        assertThatThrownBy(() -> service().save(userId, productId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A product with no picture cannot be saved.");
        verify(savedProductRepository, never()).save(any());
        verifyNoInteractions(inventoryRepository);
    }

    @Test
    void aMissingProductNeverCallsSavedSave() {
        UUID userId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service().save(userId, productId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("That product was not found.");
        verify(savedProductRepository, never()).save(any());
        verifyNoInteractions(pictureRepository);
        verifyNoInteractions(inventoryRepository);
    }

    @Test
    void secondSaveDoesNotCallSaveAgain() {
        UUID userId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        when(productRepository.findById(productId)).thenReturn(Optional.of(product(productId, true)));
        when(pictureRepository.existsByProductId(productId)).thenReturn(true);
        Instant firstSavedAt = Instant.parse("2026-12-26T09:00:00Z");
        SavedProduct existing = savedRow(userId, productId, firstSavedAt);
        when(savedProductRepository.findByUserIdAndProductId(userId, productId))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(existing));
        when(savedProductRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        SavedProductResponse first = service().save(userId, productId);
        SavedProductResponse second = service().save(userId, productId);

        verify(savedProductRepository, times(1)).save(any());
        ArgumentCaptor<SavedProduct> inserted = ArgumentCaptor.forClass(SavedProduct.class);
        verify(savedProductRepository).save(inserted.capture());
        assertThat(inserted.getValue().getUserId()).isEqualTo(userId);
        assertThat(inserted.getValue().getProductId()).isEqualTo(productId);
        assertThat(inserted.getValue().getCreatedAt()).isNotNull();
        assertThat(first.productId()).isEqualTo(productId);
        assertThat(second.createdAt()).isEqualTo(firstSavedAt);
        assertThat(second.name()).isEqualTo("Lamp");
    }

    @Test
    void removeCallsDeleteAndNeverSavesInventory() {
        UUID userId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        service().remove(userId, productId);

        verify(savedProductRepository).deleteByUserIdAndProductId(userId, productId);
        verify(inventoryRepository, never()).save(any());
        verifyNoInteractions(inventoryRepository);
    }

    @Test
    void listDoesNotCallInventorySave() {
        UUID userId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        Instant savedAt = Instant.parse("2026-12-27T08:30:00Z");
        when(savedProductRepository.findByUserIdOrderByCreatedAtDescIdDesc(userId))
                .thenReturn(List.of(savedRow(userId, productId, savedAt)));
        when(productRepository.findById(productId)).thenReturn(Optional.of(product(productId, true)));
        when(pictureRepository.existsByProductId(productId)).thenReturn(true);
        Inventory stock = inventory(productId, 7, 2);
        when(inventoryRepository.findById(productId)).thenReturn(Optional.of(stock));

        List<SavedProductResponse> rows = service().list(userId);

        assertThat(rows).hasSize(1);
        SavedProductResponse row = rows.getFirst();
        assertThat(row.productId()).isEqualTo(productId);
        assertThat(row.name()).isEqualTo("Lamp");
        assertThat(row.price()).isEqualByComparingTo("120000.00");
        assertThat(row.active()).isTrue();
        assertThat(row.pictured()).isTrue();
        assertThat(row.availableQuantity()).isEqualTo(5);
        assertThat(row.createdAt()).isEqualTo(savedAt);
        assertThat(row.canCart()).isTrue();
        verify(inventoryRepository, never()).save(any());
        verify(savedProductRepository, never()).save(any());
        assertThat(stock.getReservedQuantity()).isEqualTo(2);
        assertThat(stock.getQuantity()).isEqualTo(7);
    }

    @Test
    void listSkipsAProductDeletedFromTheCatalog() {
        UUID userId = UUID.randomUUID();
        UUID deletedId = UUID.randomUUID();
        UUID presentId = UUID.randomUUID();
        when(savedProductRepository.findByUserIdOrderByCreatedAtDescIdDesc(userId))
                .thenReturn(List.of(savedRow(userId, deletedId, Instant.parse("2026-12-27T09:00:00Z")),
                        savedRow(userId, presentId, Instant.parse("2026-12-27T08:00:00Z"))));
        when(productRepository.findById(deletedId)).thenReturn(Optional.empty());
        when(productRepository.findById(presentId)).thenReturn(Optional.of(product(presentId, true)));
        when(pictureRepository.existsByProductId(presentId)).thenReturn(true);
        when(inventoryRepository.findById(presentId)).thenReturn(Optional.empty());

        List<SavedProductResponse> rows = service().list(userId);

        assertThat(rows).extracting(SavedProductResponse::productId).containsExactly(presentId);
        assertThat(rows.getFirst().availableQuantity()).isZero();
        assertThat(rows.getFirst().canCart()).isFalse();
        verify(inventoryRepository, never()).save(any());
    }

    private static Product product(UUID id, boolean active) {
        Product product = new Product();
        product.setId(id);
        product.setName("Lamp");
        product.setPrice(new BigDecimal("120000.00"));
        product.setActive(active);
        return product;
    }

    private static SavedProduct savedRow(UUID userId, UUID productId, Instant createdAt) {
        SavedProduct row = new SavedProduct();
        row.setId(UUID.randomUUID());
        row.setUserId(userId);
        row.setProductId(productId);
        row.setCreatedAt(createdAt);
        return row;
    }

    private static Inventory inventory(UUID productId, int quantity, int reservedQuantity) {
        Inventory row = new Inventory();
        row.setProductId(productId);
        row.setQuantity(quantity);
        row.setReservedQuantity(reservedQuantity);
        row.setLastUpdated(Instant.parse("2026-12-27T07:00:00Z"));
        return row;
    }
}
