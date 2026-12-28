package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.ShelfPlaceResponse;
import com.orderprocessing.storeservice.model.Product;
import com.orderprocessing.storeservice.model.ShelfPlaceRecord;
import com.orderprocessing.storeservice.repository.InventoryRepository;
import com.orderprocessing.storeservice.repository.ProductRepository;
import com.orderprocessing.storeservice.repository.ShelfPlaceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
class ShelfPlaceServiceTest {
    @Mock private ProductRepository products;
    @Mock private ShelfPlaceRepository places;
    @Mock private InventoryRepository inventory;

    private ShelfPlaceService service() {
        return new ShelfPlaceService(products, places);
    }

    @Test
    void aMissingProductDoesNotSaveAPlace() {
        UUID productId = UUID.randomUUID();
        when(products.findById(productId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service().set(productId, "A-1"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("That product was not found.");
        verify(places, never()).save(any());
        verifyNoInteractions(inventory);
    }

    @Test
    void theSameCodeDoesNotSaveAgain() {
        UUID productId = UUID.randomUUID();
        when(products.findById(productId)).thenReturn(Optional.of(product(productId)));
        ShelfPlaceRecord existing = place(productId, "A-14", Instant.parse("2026-12-28T04:00:00Z"));
        when(places.findById(productId)).thenReturn(Optional.of(existing));

        ShelfPlaceResponse response = service().set(productId, " a 14 ");

        assertThat(response.code()).isEqualTo("A-14");
        assertThat(response.updatedAt()).isEqualTo(existing.getUpdatedAt());
        verify(places, never()).save(any());
        verifyNoInteractions(inventory);
    }

    @Test
    void aNewCodeIsStoredWithoutTouchingInventory() {
        UUID productId = UUID.randomUUID();
        when(products.findById(productId)).thenReturn(Optional.of(product(productId)));
        when(places.findById(productId)).thenReturn(Optional.empty());

        ShelfPlaceResponse response = service().set(productId, "b2");

        assertThat(response.code()).isEqualTo("B2");
        assertThat(response.name()).isEqualTo("Lamp");
        verify(places).save(any(ShelfPlaceRecord.class));
        verifyNoInteractions(inventory);
    }

    @Test
    void readingDoesNotSave() {
        UUID productId = UUID.randomUUID();
        when(places.findAllByOrderByUpdatedAtDescProductIdAsc())
                .thenReturn(List.of(place(productId, "C-1", Instant.parse("2026-12-28T03:00:00Z"))));
        when(products.findById(productId)).thenReturn(Optional.of(product(productId)));

        List<ShelfPlaceResponse> rows = service().list();

        assertThat(rows).extracting(ShelfPlaceResponse::code).containsExactly("C-1");
        verify(places, never()).save(any());
        verifyNoInteractions(inventory);
    }

    private static Product product(UUID id) {
        Product product = new Product();
        product.setId(id);
        product.setName("Lamp");
        product.setPrice(new BigDecimal("90000.00"));
        product.setActive(true);
        return product;
    }

    private static ShelfPlaceRecord place(UUID productId, String code, Instant updatedAt) {
        ShelfPlaceRecord row = new ShelfPlaceRecord();
        row.setProductId(productId);
        row.setCode(code);
        row.setUpdatedAt(updatedAt);
        return row;
    }
}
