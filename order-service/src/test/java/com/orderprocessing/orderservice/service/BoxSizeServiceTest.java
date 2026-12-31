package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.BoxSizeResponse;
import com.orderprocessing.orderservice.model.BoxSizeRecord;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.repository.BoxSizeRepository;
import com.orderprocessing.orderservice.repository.OrderRepository;
import com.orderprocessing.orderservice.shop.BoxSize;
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
class BoxSizeServiceTest {
    @Mock private OrderRepository orders;
    @Mock private BoxSizeRepository sizes;

    private BoxSizeService service() {
        return new BoxSizeService(orders, sizes);
    }

    @Test
    void aPriceWordDoesNotSaveAndDoesNotShip() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.PACKAGED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service().store(orderId, "medium toman"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A box size is not a price");
        assertThat(order.getStatus()).isEqualTo(Order.Status.PACKAGED);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("1000.00");
        verify(sizes, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void aShippedOrderDoesNotTakeASize() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.SHIPPED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service().store(orderId, "small"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A box size is stored only while the order is packaged.");
        assertThat(order.getStatus()).isEqualTo(Order.Status.SHIPPED);
        verify(sizes, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void theSameSizeWritesNothing() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.PACKAGED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(sizes.findById(orderId)).thenReturn(Optional.of(row(orderId, BoxSize.MEDIUM)));

        BoxSizeResponse response = service().store(orderId, "medium");

        assertThat(response.boxSize()).isEqualTo(BoxSize.MEDIUM);
        assertThat(response.orderStatus()).isEqualTo("PACKAGED");
        assertThat(order.getTotalAmount()).isEqualByComparingTo("1000.00");
        verify(sizes, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void aDifferentSecondSizeIsRefused() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.PACKAGED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(sizes.findById(orderId)).thenReturn(Optional.of(row(orderId, BoxSize.SMALL)));

        assertThatThrownBy(() -> service().store(orderId, "large"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A box size is stored once.");
        verify(sizes, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void aPackagedOrderStoresTheSizeWithoutShipping() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.PACKAGED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(sizes.findById(orderId)).thenReturn(Optional.empty());

        BoxSizeResponse response = service().store(orderId, " large ");

        ArgumentCaptor<BoxSizeRecord> saved = ArgumentCaptor.forClass(BoxSizeRecord.class);
        verify(sizes).save(saved.capture());
        assertThat(saved.getValue().getBoxSize()).isEqualTo(BoxSize.LARGE);
        assertThat(response.orderStatus()).isEqualTo("PACKAGED");
        assertThat(order.getStatus()).isEqualTo(Order.Status.PACKAGED);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("1000.00");
        verify(orders, never()).save(any());
    }

    @Test
    void readingDoesNotSaveTheOrder() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.PACKAGED);
        when(sizes.findAllByOrderByCreatedAtDescOrderIdAsc()).thenReturn(List.of(row(orderId, BoxSize.SMALL)));
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        assertThat(service().list()).extracting(BoxSizeResponse::boxSize).containsExactly(BoxSize.SMALL);
        assertThat(order.getStatus()).isEqualTo(Order.Status.PACKAGED);
        verify(sizes, never()).save(any());
        verify(orders, never()).save(any());
    }

    private static Order order(UUID id, Order.Status status) {
        Order order = new Order();
        order.setId(id);
        order.setStatus(status);
        order.setTotalAmount(new BigDecimal("1000.00"));
        return order;
    }

    private static BoxSizeRecord row(UUID orderId, String boxSize) {
        BoxSizeRecord row = new BoxSizeRecord();
        row.setOrderId(orderId);
        row.setBoxSize(boxSize);
        row.setCreatedAt(Instant.parse("2026-12-31T08:00:00Z"));
        return row;
    }
}
