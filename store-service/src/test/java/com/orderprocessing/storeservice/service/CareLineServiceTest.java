package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.CareLineResponse;
import com.orderprocessing.storeservice.model.CareLineRecord;
import com.orderprocessing.storeservice.model.Product;
import com.orderprocessing.storeservice.repository.CareLineRepository;
import com.orderprocessing.storeservice.repository.ProductPictureRepository;
import com.orderprocessing.storeservice.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CareLineServiceTest {
    @Mock private ProductRepository products;
    @Mock private ProductPictureRepository pictures;
    @Mock private CareLineRepository lines;

    private CareLineService service() {
        return new CareLineService(products, pictures, lines);
    }

    @Test
    void aMissingProductDoesNotSaveALine() {
        UUID productId = UUID.randomUUID();
        when(products.findById(productId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service().set(productId, "Wipe dry"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("That product was not found.");
        verify(lines, never()).save(any());
        verify(products, never()).save(any());
    }

    @Test
    void theSameLineDoesNotSaveAgainAndDoesNotChangePrice() {
        UUID productId = UUID.randomUUID();
        Product product = product(productId, new BigDecimal("150000.00"));
        when(products.findById(productId)).thenReturn(Optional.of(product));
        CareLineRecord existing = line(productId, "Wipe dry");
        when(lines.findById(productId)).thenReturn(Optional.of(existing));

        CareLineResponse response = service().set(productId, "  Wipe dry  ");

        assertThat(response.line()).isEqualTo("Wipe dry");
        assertThat(product.getPrice()).isEqualByComparingTo("150000.00");
        verify(lines, never()).save(any());
        verify(products, never()).save(any());
    }

    @Test
    void blankTextDeletesTheLine() {
        UUID productId = UUID.randomUUID();
        when(products.findById(productId)).thenReturn(Optional.of(product(productId, new BigDecimal("10.00"))));
        CareLineRecord existing = line(productId, "Old");
        when(lines.findById(productId)).thenReturn(Optional.of(existing));

        CareLineResponse response = service().set(productId, "  ");

        assertThat(response.line()).isEmpty();
        verify(lines).delete(existing);
        verify(lines, never()).save(any());
        verify(products, never()).save(any());
    }

    @Test
    void aHiddenProductIsNotShownPublicly() {
        UUID productId = UUID.randomUUID();
        when(products.findById(productId)).thenReturn(Optional.of(product(productId, new BigDecimal("10.00"))));
        when(pictures.existsByProductId(productId)).thenReturn(false);

        CareLineResponse response = service().publicRead(productId);

        assertThat(response.line()).isEmpty();
        verify(lines, never()).findById(productId);
        verify(products, never()).save(any());
    }

    @Test
    void aPicturedProductShowsTheStoredLineWithoutSaving() {
        UUID productId = UUID.randomUUID();
        Product product = product(productId, new BigDecimal("10.00"));
        product.setActive(true);
        when(products.findById(productId)).thenReturn(Optional.of(product));
        when(pictures.existsByProductId(productId)).thenReturn(true);
        when(lines.findById(productId)).thenReturn(Optional.of(line(productId, "Keep flat")));

        CareLineResponse response = service().publicRead(productId);

        assertThat(response.line()).isEqualTo("Keep flat");
        assertThat(product.getPrice()).isEqualByComparingTo("10.00");
        verify(lines, never()).save(any());
        verify(products, never()).save(any());
    }

    private static Product product(UUID id, BigDecimal price) {
        Product product = new Product();
        product.setId(id);
        product.setName("Lamp");
        product.setPrice(price);
        product.setActive(true);
        return product;
    }

    private static CareLineRecord line(UUID productId, String text) {
        CareLineRecord row = new CareLineRecord();
        row.setProductId(productId);
        row.setLine(text);
        row.setUpdatedAt(Instant.parse("2026-12-28T02:00:00Z"));
        return row;
    }
}
