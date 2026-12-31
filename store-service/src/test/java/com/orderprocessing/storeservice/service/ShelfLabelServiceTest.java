package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.ShelfLabelResponse;
import com.orderprocessing.storeservice.model.Product;
import com.orderprocessing.storeservice.model.ShelfLabelRecord;
import com.orderprocessing.storeservice.repository.ProductRepository;
import com.orderprocessing.storeservice.repository.ShelfLabelRepository;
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
class ShelfLabelServiceTest {
    @Mock private ProductRepository products;
    @Mock private ShelfLabelRepository labels;

    private ShelfLabelService service() {
        return new ShelfLabelService(products, labels);
    }

    @Test
    void aPriceWordDoesNotSave() {
        UUID productId = UUID.randomUUID();
        Product product = product(productId, true);
        when(products.findById(productId)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> service().set(productId, "blue price"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shelf label is not a price");
        assertThat(product.getPrice()).isEqualByComparingTo("450000.00");
        verify(labels, never()).save(any());
        verify(products, never()).save(any());
    }

    @Test
    void theSameLabelWritesNothing() {
        UUID productId = UUID.randomUUID();
        Product product = product(productId, true);
        when(products.findById(productId)).thenReturn(Optional.of(product));
        when(labels.findById(productId)).thenReturn(Optional.of(row(productId, "Blue jar")));

        ShelfLabelResponse response = service().set(productId, " Blue  jar ");

        assertThat(response.label()).isEqualTo("Blue jar");
        assertThat(response.shown()).isTrue();
        assertThat(product.getPrice()).isEqualByComparingTo("450000.00");
        verify(labels, never()).save(any());
        verify(products, never()).save(any());
    }

    @Test
    void aNewLabelIsStoredWithoutSavingTheProduct() {
        UUID productId = UUID.randomUUID();
        Product product = product(productId, true);
        when(products.findById(productId)).thenReturn(Optional.of(product));
        when(labels.findById(productId)).thenReturn(Optional.empty());

        ShelfLabelResponse response = service().set(productId, "Front row");

        ArgumentCaptor<ShelfLabelRecord> saved = ArgumentCaptor.forClass(ShelfLabelRecord.class);
        verify(labels).save(saved.capture());
        assertThat(saved.getValue().getLabel()).isEqualTo("Front row");
        assertThat(response.shown()).isTrue();
        assertThat(product.getPrice()).isEqualByComparingTo("450000.00");
        verify(products, never()).save(any());
    }

    @Test
    void aHiddenProductIsNotShownAndReadingDoesNotSave() {
        UUID productId = UUID.randomUUID();
        Product hidden = product(productId, false);
        when(products.findById(productId)).thenReturn(Optional.of(hidden));

        ShelfLabelResponse response = service().publicRead(productId);

        assertThat(response.shown()).isFalse();
        assertThat(response.label()).isEmpty();
        assertThat(hidden.getPrice()).isEqualByComparingTo("450000.00");
        verify(labels, never()).save(any());
        verify(products, never()).save(any());
    }

    @Test
    void listingDoesNotSave() {
        UUID productId = UUID.randomUUID();
        when(labels.findAllByOrderByUpdatedAtDescProductIdAsc()).thenReturn(List.of(row(productId, "Front row")));
        when(products.findById(productId)).thenReturn(Optional.of(product(productId, true)));

        assertThat(service().list()).extracting(ShelfLabelResponse::label).containsExactly("Front row");
        verify(labels, never()).save(any());
        verify(products, never()).save(any());
    }

    private static Product product(UUID id, boolean active) {
        Product product = new Product();
        product.setId(id);
        product.setActive(active);
        product.setPrice(new BigDecimal("450000.00"));
        return product;
    }

    private static ShelfLabelRecord row(UUID productId, String label) {
        ShelfLabelRecord row = new ShelfLabelRecord();
        row.setProductId(productId);
        row.setLabel(label);
        row.setUpdatedAt(Instant.parse("2026-12-31T08:00:00Z"));
        return row;
    }
}
