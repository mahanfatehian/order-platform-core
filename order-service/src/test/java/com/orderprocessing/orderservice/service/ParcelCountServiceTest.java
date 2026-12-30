package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.ParcelCountResponse;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.model.ParcelCountRecord;
import com.orderprocessing.orderservice.repository.OrderRepository;
import com.orderprocessing.orderservice.repository.ParcelCountRepository;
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
class ParcelCountServiceTest {
    @Mock private OrderRepository orders;
    @Mock private ParcelCountRepository counts;

    private ParcelCountService service() {
        return new ParcelCountService(orders, counts);
    }

    @Test
    void aShippedOrderDoesNotTakeACount() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.SHIPPED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service().store(orderId, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A parcel count is stored only while the order is packaged.");
        assertThat(order.getStatus()).isEqualTo(Order.Status.SHIPPED);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("1000.00");
        verify(counts, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void theSameCountWritesNothing() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.PACKAGED);
        ParcelCountRecord existing = row(orderId, 2);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(counts.findById(orderId)).thenReturn(Optional.of(existing));

        ParcelCountResponse response = service().store(orderId, 2);

        assertThat(response.pieces()).isEqualTo(2);
        assertThat(response.orderStatus()).isEqualTo("PACKAGED");
        assertThat(order.getStatus()).isEqualTo(Order.Status.PACKAGED);
        verify(counts, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void aDifferentSecondCountIsRefused() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.PACKAGED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(counts.findById(orderId)).thenReturn(Optional.of(row(orderId, 2)));

        assertThatThrownBy(() -> service().store(orderId, 3))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A parcel count is stored once.");
        verify(counts, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void aPackagedOrderStoresTheCountWithoutShipping() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.PACKAGED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(counts.findById(orderId)).thenReturn(Optional.empty());

        ParcelCountResponse response = service().store(orderId, 3);

        ArgumentCaptor<ParcelCountRecord> saved = ArgumentCaptor.forClass(ParcelCountRecord.class);
        verify(counts).save(saved.capture());
        assertThat(saved.getValue().getPieces()).isEqualTo(3);
        assertThat(response.orderStatus()).isEqualTo("PACKAGED");
        assertThat(order.getStatus()).isEqualTo(Order.Status.PACKAGED);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("1000.00");
        verify(orders, never()).save(any());
    }

    @Test
    void readingDoesNotSaveTheOrder() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.PACKAGED);
        when(counts.findAllByOrderByCreatedAtDescOrderIdAsc()).thenReturn(List.of(row(orderId, 2)));
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        assertThat(service().list()).extracting(ParcelCountResponse::pieces).containsExactly(2);
        verify(counts, never()).save(any());
        verify(orders, never()).save(any());
    }

    private static Order order(UUID id, Order.Status status) {
        Order order = new Order();
        order.setId(id);
        order.setStatus(status);
        order.setTotalAmount(new BigDecimal("1000.00"));
        return order;
    }

    private static ParcelCountRecord row(UUID orderId, int pieces) {
        ParcelCountRecord row = new ParcelCountRecord();
        row.setOrderId(orderId);
        row.setPieces(pieces);
        row.setCreatedAt(Instant.parse("2026-12-30T08:00:00Z"));
        return row;
    }
}
