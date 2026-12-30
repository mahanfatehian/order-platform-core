package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.ReorderPointResponse;
import com.orderprocessing.storeservice.model.Inventory;
import com.orderprocessing.storeservice.model.Product;
import com.orderprocessing.storeservice.model.ReorderPointRecord;
import com.orderprocessing.storeservice.repository.InventoryRepository;
import com.orderprocessing.storeservice.repository.ProductRepository;
import com.orderprocessing.storeservice.repository.ReorderPointRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReorderPointServiceTest {
    @Mock private ProductRepository products;
    @Mock private InventoryRepository inventory;
    @Mock private ReorderPointRepository points;

    private ReorderPointService service() {
        return new ReorderPointService(products, inventory, points);
    }

    @Test
    void aPriceWordDoesNotSave() {
        UUID productId = UUID.randomUUID();
        when(products.findById(productId)).thenReturn(Optional.of(new Product()));

        assertThatThrownBy(() -> service().set(productId, "8 toman"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A reorder point is not a price");
        verify(points, never()).save(any());
        verify(inventory, never()).save(any());
        verify(products, never()).save(any());
    }

    @Test
    void theSamePointWritesNothing() {
        UUID productId = UUID.randomUUID();
        when(products.findById(productId)).thenReturn(Optional.of(new Product()));
        when(points.findById(productId)).thenReturn(Optional.of(row(productId, 8)));

        ReorderPointResponse response = service().set(productId, "8");

        assertThat(response.units()).isEqualTo(8);
        assertThat(response.available()).isNull();
        verify(points, never()).save(any());
        verify(inventory, never()).save(any());
    }

    @Test
    void aNewPointIsStoredWithoutTouchingInventory() {
        UUID productId = UUID.randomUUID();
        when(products.findById(productId)).thenReturn(Optional.of(new Product()));
        when(points.findById(productId)).thenReturn(Optional.empty());

        ReorderPointResponse response = service().set(productId, " 6 ");

        ArgumentCaptor<ReorderPointRecord> saved = ArgumentCaptor.forClass(ReorderPointRecord.class);
        verify(points).save(saved.capture());
        assertThat(saved.getValue().getUnits()).isEqualTo(6);
        assertThat(response.units()).isEqualTo(6);
        verify(inventory, never()).save(any());
        verify(products, never()).save(any());
    }

    @Test
    void theShortListReadsAvailabilityAndDoesNotSave() {
        UUID shortId = UUID.randomUUID();
        UUID plentyId = UUID.randomUUID();
        UUID missingId = UUID.randomUUID();
        when(points.findAllByOrderByUpdatedAtDescProductIdAsc()).thenReturn(List.of(
                row(shortId, 5), row(plentyId, 2), row(missingId, 4)));
        when(inventory.findById(shortId)).thenReturn(Optional.of(stock(shortId, 5, 1)));
        when(inventory.findById(plentyId)).thenReturn(Optional.of(stock(plentyId, 9, 0)));
        when(inventory.findById(missingId)).thenReturn(Optional.empty());

        List<ReorderPointResponse> rows = service().shortList();

        assertThat(rows).extracting(ReorderPointResponse::productId).containsExactly(shortId);
        assertThat(rows.getFirst().available()).isEqualTo(4);
        Inventory unchanged = stock(shortId, 5, 1);
        assertThat(unchanged.getQuantity()).isEqualTo(5);
        assertThat(unchanged.getReservedQuantity()).isEqualTo(1);
        verify(inventory, never()).save(any());
        verify(points, never()).save(any());
    }

    private static ReorderPointRecord row(UUID productId, int units) {
        ReorderPointRecord row = new ReorderPointRecord();
        row.setProductId(productId);
        row.setUnits(units);
        row.setUpdatedAt(Instant.parse("2026-12-30T08:00:00Z"));
        return row;
    }

    private static Inventory stock(UUID productId, int quantity, int reserved) {
        Inventory inventory = new Inventory();
        inventory.setProductId(productId);
        inventory.setQuantity(quantity);
        inventory.setReservedQuantity(reserved);
        return inventory;
    }
}
