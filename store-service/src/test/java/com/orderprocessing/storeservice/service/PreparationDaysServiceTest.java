package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.PreparationDaysResponse;
import com.orderprocessing.storeservice.model.PreparationDaysRecord;
import com.orderprocessing.storeservice.model.Product;
import com.orderprocessing.storeservice.repository.PreparationDaysRepository;
import com.orderprocessing.storeservice.repository.ProductRepository;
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
class PreparationDaysServiceTest {
    @Mock private ProductRepository products;
    @Mock private PreparationDaysRepository waits;

    private PreparationDaysService service() {
        return new PreparationDaysService(products, waits);
    }

    @Test
    void aPriceWordDoesNotSave() {
        UUID productId = UUID.randomUUID();
        Product product = product(productId, true);
        when(products.findById(productId)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> service().set(productId, "3 rials"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Preparation days are not a price");
        assertThat(product.getPrice()).isEqualByComparingTo("450000.00");
        verify(waits, never()).save(any());
        verify(products, never()).save(any());
    }

    @Test
    void theSameWaitWritesNothing() {
        UUID productId = UUID.randomUUID();
        Product product = product(productId, true);
        when(products.findById(productId)).thenReturn(Optional.of(product));
        when(waits.findById(productId)).thenReturn(Optional.of(row(productId, 2)));

        PreparationDaysResponse response = service().set(productId, "2");

        assertThat(response.days()).isEqualTo(2);
        assertThat(response.shown()).isTrue();
        assertThat(product.getPrice()).isEqualByComparingTo("450000.00");
        verify(waits, never()).save(any());
        verify(products, never()).save(any());
    }

    @Test
    void aNewWaitIsStoredWithoutSavingTheProduct() {
        UUID productId = UUID.randomUUID();
        Product product = product(productId, true);
        when(products.findById(productId)).thenReturn(Optional.of(product));
        when(waits.findById(productId)).thenReturn(Optional.empty());

        PreparationDaysResponse response = service().set(productId, " 0 ");

        ArgumentCaptor<PreparationDaysRecord> saved = ArgumentCaptor.forClass(PreparationDaysRecord.class);
        verify(waits).save(saved.capture());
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

        PreparationDaysResponse response = service().publicRead(productId);

        assertThat(response.shown()).isFalse();
        assertThat(response.days()).isZero();
        assertThat(hidden.getPrice()).isEqualByComparingTo("450000.00");
        verify(waits, never()).save(any());
        verify(products, never()).save(any());
    }

    @Test
    void listingDoesNotSave() {
        UUID productId = UUID.randomUUID();
        when(waits.findAllByOrderByUpdatedAtDescProductIdAsc()).thenReturn(List.of(row(productId, 5)));
        when(products.findById(productId)).thenReturn(Optional.of(product(productId, true)));

        assertThat(service().list()).extracting(PreparationDaysResponse::days).containsExactly(5);
        verify(waits, never()).save(any());
        verify(products, never()).save(any());
    }

    private static Product product(UUID id, boolean active) {
        Product product = new Product();
        product.setId(id);
        product.setActive(active);
        product.setPrice(new BigDecimal("450000.00"));
        return product;
    }

    private static PreparationDaysRecord row(UUID productId, int days) {
        PreparationDaysRecord row = new PreparationDaysRecord();
        row.setProductId(productId);
        row.setDays(days);
        row.setUpdatedAt(Instant.parse("2027-01-01T04:00:00Z"));
        return row;
    }
}
