package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.AskForNameResponse;
import com.orderprocessing.orderservice.model.AskForNameRecord;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.repository.AskForNameRepository;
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
class AskForNameServiceTest {
    @Mock private OrderRepository orders;
    @Mock private AskForNameRepository names;

    private AskForNameService service() {
        return new AskForNameService(orders, names);
    }

    @Test
    void aCardNumberDoesNotSaveAndDoesNotDeliver() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.SHIPPED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service().store(orderId, "4111111111111111"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("An ask-for name cannot store a card number");
        assertThat(order.getStatus()).isEqualTo(Order.Status.SHIPPED);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("250000.00");
        verify(names, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void aPackagedOrderIsRefused() {
        UUID orderId = UUID.randomUUID();
        Order packaged = order(orderId, Order.Status.PACKAGED);
        when(orders.findById(orderId)).thenReturn(Optional.of(packaged));

        assertThatThrownBy(() -> service().store(orderId, "Reza Karimi"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("An ask-for name is stored only while the order is shipped.");
        assertThat(packaged.getStatus()).isEqualTo(Order.Status.PACKAGED);
        verify(names, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void theSameNameWritesNothingAndASecondNameIsRefused() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.SHIPPED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(names.findById(orderId)).thenReturn(Optional.of(row(orderId, "Reza Karimi")));

        AskForNameResponse same = service().store(orderId, "Reza Karimi");
        assertThat(same.name()).isEqualTo("Reza Karimi");
        verify(names, never()).save(any());

        assertThatThrownBy(() -> service().store(orderId, "Niloofar"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("An ask-for name is stored once.");
        assertThat(order.getStatus()).isEqualTo(Order.Status.SHIPPED);
        verify(orders, never()).save(any());
    }

    @Test
    void aNewNameIsStoredWithoutSavingTheOrder() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.SHIPPED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(names.findById(orderId)).thenReturn(Optional.empty());

        AskForNameResponse response = service().store(orderId, "  Reza Karimi ");

        ArgumentCaptor<AskForNameRecord> saved = ArgumentCaptor.forClass(AskForNameRecord.class);
        verify(names).save(saved.capture());
        assertThat(saved.getValue().getName()).isEqualTo("Reza Karimi");
        assertThat(response.orderStatus()).isEqualTo("SHIPPED");
        assertThat(order.getTotalAmount()).isEqualByComparingTo("250000.00");
        verify(orders, never()).save(any());
    }

    @Test
    void listingDoesNotSave() {
        UUID orderId = UUID.randomUUID();
        when(names.findAllByOrderByCreatedAtDescOrderIdAsc()).thenReturn(List.of(row(orderId, "Reza Karimi")));
        when(orders.findById(orderId)).thenReturn(Optional.of(order(orderId, Order.Status.SHIPPED)));

        assertThat(service().list()).extracting(AskForNameResponse::name).containsExactly("Reza Karimi");
        verify(names, never()).save(any());
        verify(orders, never()).save(any());
    }

    private static Order order(UUID id, Order.Status status) {
        Order order = new Order();
        order.setId(id);
        order.setUserId(UUID.randomUUID());
        order.setStatus(status);
        order.setTotalAmount(new BigDecimal("250000.00"));
        return order;
    }

    private static AskForNameRecord row(UUID orderId, String name) {
        AskForNameRecord row = new AskForNameRecord();
        row.setOrderId(orderId);
        row.setName(name);
        row.setCreatedAt(Instant.parse("2027-01-01T04:00:00Z"));
        return row;
    }
}
