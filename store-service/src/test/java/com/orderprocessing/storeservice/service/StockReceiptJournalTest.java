package com.orderprocessing.storeservice.service;

import com.orderprocessing.storeservice.dto.PageResponse;
import com.orderprocessing.storeservice.dto.StockReceiptResponse;
import com.orderprocessing.storeservice.model.Inventory;
import com.orderprocessing.storeservice.model.StockReceipt;
import com.orderprocessing.storeservice.repository.InventoryRepository;
import com.orderprocessing.storeservice.repository.StockReceiptRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.lang.reflect.Field;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StockReceiptJournalTest {
    @Mock StockReceiptRepository receipts;
    @InjectMocks StockReceiptJournal journal;

    @Test
    void twoReceiptsComeBackNewestFirstAndStockIsUntouched() {
        Inventory stock = new Inventory();
        stock.setProductId(UUID.randomUUID());
        stock.setQuantity(12);
        stock.setReservedQuantity(4);
        Instant olderAt = Instant.parse("2026-11-01T08:00:00Z");
        Instant newerAt = Instant.parse("2026-11-02T08:00:00Z");
        StockReceipt older = receipt(olderAt, 2, "opening crate");
        StockReceipt newer = receipt(newerAt, 5, "second crate");
        when(receipts.findAllByOrderByCreatedAtDescIdDesc(any())).thenAnswer(invocation -> {
            Pageable pageable = invocation.getArgument(0);
            Comparator<StockReceipt> comparator = Comparator.comparing(StockReceipt::getCreatedAt)
                    .thenComparing(StockReceipt::getId);
            Sort.Order created = pageable.getSort().getOrderFor("createdAt");
            if (created != null && created.isDescending()) {
                comparator = comparator.reversed();
            }
            List<StockReceipt> sorted = List.of(older, newer).stream().sorted(comparator).toList();
            int start = (int) pageable.getOffset();
            int end = Math.min(start + pageable.getPageSize(), sorted.size());
            List<StockReceipt> slice = start >= sorted.size() ? List.of() : sorted.subList(start, end);
            return new PageImpl<>(slice, pageable, sorted.size());
        });

        PageResponse<StockReceiptResponse> page = journal.list(0, 20);

        assertThat(page.content()).extracting(StockReceiptResponse::createdAt).containsExactly(newerAt, olderAt);
        assertThat(page.content()).extracting(StockReceiptResponse::quantity).containsExactly(5, 2);
        assertThat(page.content()).extracting(StockReceiptResponse::reason)
                .containsExactly("second crate", "opening crate");
        assertThat(stock.getQuantity()).isEqualTo(12);
        assertThat(stock.getReservedQuantity()).isEqualTo(4);
        verify(receipts, never()).save(any());
        verify(receipts, never()).saveAndFlush(any());
        verify(receipts, never()).delete(any());
        assertThat(StockReceiptJournal.class.getDeclaredFields())
                .extracting(Field::getType)
                .doesNotContain(InventoryRepository.class);
    }

    @Test
    void thePageRequestIsNewestFirstAndBounded() {
        when(receipts.findAllByOrderByCreatedAtDescIdDesc(any())).thenReturn(new PageImpl<>(List.of()));

        journal.list(-3, 500);

        org.mockito.ArgumentCaptor<Pageable> captor = org.mockito.ArgumentCaptor.forClass(Pageable.class);
        verify(receipts).findAllByOrderByCreatedAtDescIdDesc(captor.capture());
        assertThat(captor.getValue().getPageNumber()).isZero();
        assertThat(captor.getValue().getPageSize()).isEqualTo(100);
        assertThat(captor.getValue().getSort().getOrderFor("createdAt").isDescending()).isTrue();
    }

    private static StockReceipt receipt(Instant createdAt, int quantity, String reason) {
        StockReceipt receipt = new StockReceipt();
        receipt.setId(UUID.randomUUID());
        receipt.setProductId(UUID.randomUUID());
        receipt.setQuantity(quantity);
        receipt.setReason(reason);
        receipt.setIdempotencyKey(UUID.randomUUID().toString());
        receipt.setRequestHash("hash");
        receipt.setCreatedAt(createdAt);
        return receipt;
    }
}
