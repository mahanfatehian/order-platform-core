package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.WarrantyDaysResponse;
import com.orderprocessing.storeservice.model.Product;
import com.orderprocessing.storeservice.model.WarrantyDaysRecord;
import com.orderprocessing.storeservice.repository.ProductRepository;
import com.orderprocessing.storeservice.repository.WarrantyDaysRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WarrantyDaysServiceTest {
    @Mock private ProductRepository products;
    @Mock private WarrantyDaysRepository warranties;

    private WarrantyDaysService service() {
        return new WarrantyDaysService(products, warranties);
    }

    @Test
    void aPriceWordDoesNotSave() {
        UUID productId = UUID.randomUUID();
        Product product = product(productId, true);
        when(products.findById(productId)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> service().set(productId, "90 rials"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Warranty days are not a price");
        assertThat(product.getPrice()).isEqualByComparingTo("450000.00");
        verify(warranties, never()).save(any());
        verify(products, never()).save(any());
    }

    @Test
    void theSameDaysWriteNothing() {
        UUID productId = UUID.randomUUID();
        Product product = product(productId, true);
        when(products.findById(productId)).thenReturn(Optional.of(product));
        when(warranties.findById(productId)).thenReturn(Optional.of(row(productId, 30)));

        WarrantyDaysResponse response = service().set(productId, "30");

        assertThat(response.days()).isEqualTo(30);
        assertThat(response.shown()).isTrue();
        assertThat(product.getPrice()).isEqualByComparingTo("450000.00");
        verify(warranties, never()).save(any());
        verify(products, never()).save(any());
    }

    @Test
    void aNewLengthIsStoredWithoutSavingTheProduct() {
        UUID productId = UUID.randomUUID();
        Product product = product(productId, true);
        when(products.findById(productId)).thenReturn(Optional.of(product));
        when(warranties.findById(productId)).thenReturn(Optional.empty());

        WarrantyDaysResponse response = service().set(productId, " 0 ");

        ArgumentCaptor<WarrantyDaysRecord> saved = ArgumentCaptor.forClass(WarrantyDaysRecord.class);
        verify(warranties).save(saved.capture());
        assertThat(saved.getValue().getDays()).isZero();
        assertThat(response.days()).isZero();
        assertThat(response.shown()).isTrue();
        assertThat(product.getPrice()).isEqualByComparingTo("450000.00");
        verify(products, never()).save(any());
    }

    @Test
    void aHiddenProductIsNotShownAndReadingDoesNotSave() {
        UUID productId = UUID.randomUUID();
        Product hidden = product(productId, false);
        when(products.findById(productId)).thenReturn(Optional.of(hidden));

        WarrantyDaysResponse response = service().publicRead(productId);

        assertThat(response.shown()).isFalse();
        assertThat(response.days()).isZero();
        assertThat(hidden.getPrice()).isEqualByComparingTo("450000.00");
        verify(warranties, never()).save(any());
        verify(products, never()).save(any());
    }

    @Test
    void listingDoesNotSave() {
        UUID productId = UUID.randomUUID();
        when(warranties.findAllByOrderByUpdatedAtDescProductIdAsc()).thenReturn(List.of(row(productId, 14)));
        when(products.findById(productId)).thenReturn(Optional.of(product(productId, true)));

        assertThat(service().list()).extracting(WarrantyDaysResponse::days).containsExactly(14);
        verify(warranties, never()).save(any());
        verify(products, never()).save(any());
    }

    private static Product product(UUID id, boolean active) {
        Product product = new Product();
        product.setId(id);
        product.setActive(active);
        product.setPrice(new BigDecimal("450000.00"));
        return product;
    }

    private static WarrantyDaysRecord row(UUID productId, int days) {
        WarrantyDaysRecord row = new WarrantyDaysRecord();
        row.setProductId(productId);
        row.setDays(days);
        row.setUpdatedAt(Instant.parse("2026-12-31T08:00:00Z"));
        return row;
    }
}
