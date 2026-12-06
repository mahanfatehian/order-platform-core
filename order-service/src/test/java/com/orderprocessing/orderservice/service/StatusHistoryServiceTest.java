package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.model.OrderStatusHistory;
import com.orderprocessing.orderservice.repository.OrderStatusHistoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StatusHistoryServiceTest {
    @Mock OrderStatusHistoryRepository history;

    @Test
    void theReadReturnsNewestFirstAndDoesNotSave() {
        OrderStatusHistory row = OrderStatusHistory.record(UUID.randomUUID(), UUID.randomUUID(),
                Order.Status.CONFIRMED, Order.Status.PACKAGED, null, "WAREHOUSE", "packed", "corr", Instant.now());
        when(history.findAllByOrderByRecordedAtDesc(any(Pageable.class))).thenReturn(List.of(row));

        StatusHistoryPage page = new StatusHistoryService(history).latest();

        assertThat(page.rows()).hasSize(1);
        assertThat(page.rows().getFirst().toStatus()).isEqualTo("PACKAGED");
        verify(history, never()).save(any());
    }
}
