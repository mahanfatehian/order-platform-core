package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.ProductWeightResponse;
import com.orderprocessing.storeservice.model.Product;
import com.orderprocessing.storeservice.model.ProductWeightRecord;
import com.orderprocessing.storeservice.repository.ProductRepository;
import com.orderprocessing.storeservice.repository.ProductWeightRepository;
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
class ProductWeightServiceTest {
    @Mock private ProductRepository products;
    @Mock private ProductWeightRepository weights;

    private ProductWeightService service() {
        return new ProductWeightService(products, weights);
    }

    @Test
    void aPriceWordDoesNotChangeThePrice() {
        UUID productId = UUID.randomUUID();
        Product product = product(productId, true);
        when(products.findById(productId)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> service().set(productId, "1200 rials"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A product weight is not a price");
        assertThat(product.getPrice()).isEqualByComparingTo("450000.00");
        verify(weights, never()).save(any());
        verify(products, never()).save(any());
    }

    @Test
    void theSameWeightWritesNothing() {
        UUID productId = UUID.randomUUID();
        Product product = product(productId, true);
        when(products.findById(productId)).thenReturn(Optional.of(product));
        when(weights.findById(productId)).thenReturn(Optional.of(row(productId, 800)));

        ProductWeightResponse response = service().set(productId, "800");

        assertThat(response.grams()).isEqualTo(800);
        assertThat(response.shown()).isTrue();
        assertThat(product.getPrice()).isEqualByComparingTo("450000.00");
        verify(weights, never()).save(any());
        verify(products, never()).save(any());
    }

    @Test
    void aNewWeightIsStoredWithoutSavingTheProduct() {
        UUID productId = UUID.randomUUID();
        Product product = product(productId, true);
        when(products.findById(productId)).thenReturn(Optional.of(product));
        when(weights.findById(productId)).thenReturn(Optional.empty());

        ProductWeightResponse response = service().set(productId, " 1250 ");

        ArgumentCaptor<ProductWeightRecord> saved = ArgumentCaptor.forClass(ProductWeightRecord.class);
        verify(weights).save(saved.capture());
        assertThat(saved.getValue().getGrams()).isEqualTo(1250);
        assertThat(response.grams()).isEqualTo(1250);
        assertThat(product.getPrice()).isEqualByComparingTo("450000.00");
        verify(products, never()).save(any());
    }

    @Test
    void aHiddenProductIsNotShownAndReadingDoesNotSave() {
        UUID productId = UUID.randomUUID();
        Product hidden = product(productId, false);
        when(products.findById(productId)).thenReturn(Optional.of(hidden));

        ProductWeightResponse response = service().publicRead(productId);

        assertThat(response.shown()).isFalse();
        assertThat(response.grams()).isZero();
        assertThat(hidden.getPrice()).isEqualByComparingTo("450000.00");
        verify(weights, never()).save(any());
        verify(products, never()).save(any());
    }

    @Test
    void listingDoesNotSave() {
        UUID productId = UUID.randomUUID();
        when(weights.findAllByOrderByUpdatedAtDescProductIdAsc()).thenReturn(List.of(row(productId, 400)));
        when(products.findById(productId)).thenReturn(Optional.of(product(productId, true)));

        assertThat(service().list()).extracting(ProductWeightResponse::grams).containsExactly(400);
        verify(weights, never()).save(any());
        verify(products, never()).save(any());
    }

    private static Product product(UUID id, boolean active) {
        Product product = new Product();
        product.setId(id);
        product.setActive(active);
        product.setPrice(new BigDecimal("450000.00"));
        return product;
    }

    private static ProductWeightRecord row(UUID productId, int grams) {
        ProductWeightRecord row = new ProductWeightRecord();
        row.setProductId(productId);
        row.setGrams(grams);
        row.setUpdatedAt(Instant.parse("2026-12-30T08:00:00Z"));
        return row;
    }
}
