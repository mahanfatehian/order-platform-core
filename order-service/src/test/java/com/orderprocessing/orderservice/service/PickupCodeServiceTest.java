package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.PickupCodeResponse;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.model.PickupCodeRecord;
import com.orderprocessing.orderservice.repository.OrderRepository;
import com.orderprocessing.orderservice.repository.PickupCodeRepository;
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
class PickupCodeServiceTest {
    @Mock private OrderRepository orders;
    @Mock private PickupCodeRepository codes;

    private PickupCodeService service() {
        return new PickupCodeService(orders, codes);
    }

    @Test
    void aCardNumberDoesNotSaveAndDoesNotShip() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, UUID.randomUUID(), Order.Status.PACKAGED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service().store(orderId, "4111111111111111"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A pickup code cannot store a card number");
        assertThat(order.getStatus()).isEqualTo(Order.Status.PACKAGED);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("180000.00");
        verify(codes, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void theSameCodeWritesNothingAndADifferentCodeIsRefused() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, UUID.randomUUID(), Order.Status.PACKAGED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(codes.findById(orderId)).thenReturn(Optional.of(row(orderId, "4821")));

        PickupCodeResponse same = service().store(orderId, "4821");
        assertThat(same.code()).isEqualTo("4821");
        assertThat(same.orderStatus()).isEqualTo("PACKAGED");

        assertThatThrownBy(() -> service().store(orderId, "9999"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A pickup code is stored once.");
        assertThat(order.getTotalAmount()).isEqualByComparingTo("180000.00");
        verify(codes, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void aPackagedOrderStoresTheCodeWithoutShipping() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, UUID.randomUUID(), Order.Status.PACKAGED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(codes.findById(orderId)).thenReturn(Optional.empty());

        PickupCodeResponse response = service().store(orderId, " 1204 ");

        ArgumentCaptor<PickupCodeRecord> saved = ArgumentCaptor.forClass(PickupCodeRecord.class);
        verify(codes).save(saved.capture());
        assertThat(saved.getValue().getCode()).isEqualTo("1204");
        assertThat(response.orderStatus()).isEqualTo("PACKAGED");
        assertThat(order.getStatus()).isEqualTo(Order.Status.PACKAGED);
        verify(orders, never()).save(any());
    }

    @Test
    void theOwnerReadsTheCodeAndAnotherCustomerDoesNot() {
        UUID orderId = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        Order order = order(orderId, owner, Order.Status.PACKAGED);
        when(codes.findAllByOrderByCreatedAtDescOrderIdAsc()).thenReturn(List.of(row(orderId, "1204")));
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        assertThat(service().mine(owner)).extracting(PickupCodeResponse::code).containsExactly("1204");
        assertThat(service().mine(UUID.randomUUID())).isEmpty();
        assertThat(service().list()).extracting(PickupCodeResponse::code).containsExactly("1204");
        assertThat(order.getStatus()).isEqualTo(Order.Status.PACKAGED);
        verify(codes, never()).save(any());
        verify(orders, never()).save(any());
    }

    private static Order order(UUID id, UUID userId, Order.Status status) {
        Order order = new Order();
        order.setId(id);
        order.setUserId(userId);
        order.setStatus(status);
        order.setTotalAmount(new BigDecimal("180000.00"));
        return order;
    }

    private static PickupCodeRecord row(UUID orderId, String code) {
        PickupCodeRecord row = new PickupCodeRecord();
        row.setOrderId(orderId);
        row.setCode(code);
        row.setCreatedAt(Instant.parse("2026-12-31T08:00:00Z"));
        return row;
    }
}
