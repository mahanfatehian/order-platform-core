package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.DoorCodeResponse;
import com.orderprocessing.orderservice.model.DoorCodeRecord;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.repository.DoorCodeRepository;
import com.orderprocessing.orderservice.repository.OrderRepository;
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
class DoorCodeServiceTest {
    @Mock private OrderRepository orders;
    @Mock private DoorCodeRepository codes;

    private DoorCodeService service() {
        return new DoorCodeService(orders, codes);
    }

    @Test
    void aCardNumberDoesNotSaveAndDoesNotShip() {
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        Order order = order(orderId, customerId, Order.Status.CONFIRMED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service().store(customerId, orderId, "4111111111111111"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A door code cannot store a card number");
        assertThat(order.getStatus()).isEqualTo(Order.Status.CONFIRMED);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("250000.00");
        verify(codes, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void anotherCustomerAndAShippedOrderAreRefused() {
        UUID orderId = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        Order confirmed = order(orderId, owner, Order.Status.CONFIRMED);
        when(orders.findById(orderId)).thenReturn(Optional.of(confirmed));

        assertThatThrownBy(() -> service().store(UUID.randomUUID(), orderId, "B12"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A door code is stored only by the customer who owns the order.");

        Order shipped = order(orderId, owner, Order.Status.SHIPPED);
        when(orders.findById(orderId)).thenReturn(Optional.of(shipped));
        assertThatThrownBy(() -> service().store(owner, orderId, "B12"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A door code is stored only while the order is confirmed.");
        assertThat(shipped.getStatus()).isEqualTo(Order.Status.SHIPPED);
        verify(codes, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void theSameCodeWritesNothingAndASecondCodeIsRefused() {
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        Order order = order(orderId, customerId, Order.Status.CONFIRMED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(codes.findByOrderId(orderId)).thenReturn(Optional.of(row(orderId, customerId, "B12")));

        DoorCodeResponse same = service().store(customerId, orderId, "b-12");
        assertThat(same.code()).isEqualTo("B12");
        verify(codes, never()).save(any());

        assertThatThrownBy(() -> service().store(customerId, orderId, "C9"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A door code is stored once.");
        assertThat(order.getStatus()).isEqualTo(Order.Status.CONFIRMED);
        verify(orders, never()).save(any());
    }

    @Test
    void aNewCodeIsStoredWithoutSavingTheOrder() {
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        Order order = order(orderId, customerId, Order.Status.CONFIRMED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(codes.findByOrderId(orderId)).thenReturn(Optional.empty());

        DoorCodeResponse response = service().store(customerId, orderId, "gate4");

        ArgumentCaptor<DoorCodeRecord> saved = ArgumentCaptor.forClass(DoorCodeRecord.class);
        verify(codes).save(saved.capture());
        assertThat(saved.getValue().getCode()).isEqualTo("GATE4");
        assertThat(response.code()).isEqualTo("GATE4");
        assertThat(response.orderStatus()).isEqualTo("CONFIRMED");
        assertThat(order.getTotalAmount()).isEqualByComparingTo("250000.00");
        verify(orders, never()).save(any());
    }

    @Test
    void readingTheQueueDoesNotSave() {
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        when(codes.findAllByOrderByCreatedAtAscIdAsc()).thenReturn(List.of(row(orderId, customerId, "B12")));
        when(orders.findById(orderId)).thenReturn(Optional.of(order(orderId, customerId, Order.Status.CONFIRMED)));

        assertThat(service().queue()).extracting(DoorCodeResponse::code).containsExactly("B12");
        verify(codes, never()).save(any());
        verify(orders, never()).save(any());
    }

    private static Order order(UUID id, UUID userId, Order.Status status) {
        Order order = new Order();
        order.setId(id);
        order.setUserId(userId);
        order.setStatus(status);
        order.setTotalAmount(new BigDecimal("250000.00"));
        return order;
    }

    private static DoorCodeRecord row(UUID orderId, UUID customerId, String code) {
        DoorCodeRecord row = new DoorCodeRecord();
        row.setId(UUID.randomUUID());
        row.setOrderId(orderId);
        row.setCustomerId(customerId);
        row.setCode(code);
        row.setCreatedAt(Instant.parse("2027-01-01T04:00:00Z"));
        return row;
    }
}
