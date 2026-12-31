package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.GiftNoteResponse;
import com.orderprocessing.orderservice.model.GiftNoteRecord;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.repository.GiftNoteRepository;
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
class GiftNoteServiceTest {
    @Mock private OrderRepository orders;
    @Mock private GiftNoteRepository notes;

    private GiftNoteService service() {
        return new GiftNoteService(orders, notes);
    }

    @Test
    void aCardNumberDoesNotSaveAndDoesNotCharge() {
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        Order order = order(orderId, customerId, Order.Status.CONFIRMED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service().store(customerId, orderId, "4111111111111111"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A gift note cannot store a card number");
        assertThat(order.getStatus()).isEqualTo(Order.Status.CONFIRMED);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("250000.00");
        verify(notes, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void anotherCustomerAndAPackagedOrderAreRefused() {
        UUID orderId = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        Order confirmed = order(orderId, owner, Order.Status.CONFIRMED);
        when(orders.findById(orderId)).thenReturn(Optional.of(confirmed));

        assertThatThrownBy(() -> service().store(UUID.randomUUID(), orderId, "For Niloofar"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A gift note is stored only by the customer who owns the order.");

        Order packaged = order(orderId, owner, Order.Status.PACKAGED);
        when(orders.findById(orderId)).thenReturn(Optional.of(packaged));
        assertThatThrownBy(() -> service().store(owner, orderId, "For Niloofar"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A gift note is stored only while the order is confirmed.");
        assertThat(packaged.getStatus()).isEqualTo(Order.Status.PACKAGED);
        verify(notes, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void theSameNoteWritesNothing() {
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        Order order = order(orderId, customerId, Order.Status.CONFIRMED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(notes.findByOrderId(orderId)).thenReturn(Optional.of(row(orderId, customerId, "For Niloofar")));

        GiftNoteResponse response = service().store(customerId, orderId, " For  Niloofar ");

        assertThat(response.note()).isEqualTo("For Niloofar");
        assertThat(response.orderStatus()).isEqualTo("CONFIRMED");
        assertThat(order.getTotalAmount()).isEqualByComparingTo("250000.00");
        verify(notes, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void aDifferentSecondNoteIsRefused() {
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        Order order = order(orderId, customerId, Order.Status.CONFIRMED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(notes.findByOrderId(orderId)).thenReturn(Optional.of(row(orderId, customerId, "For Niloofar")));

        assertThatThrownBy(() -> service().store(customerId, orderId, "For Reza"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A gift note is stored once.");
        verify(notes, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void aConfirmedOrderStoresTheNoteWithoutChangingStatus() {
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        Order order = order(orderId, customerId, Order.Status.CONFIRMED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(notes.findByOrderId(orderId)).thenReturn(Optional.empty());

        GiftNoteResponse response = service().store(customerId, orderId, "Leave by the desk");

        ArgumentCaptor<GiftNoteRecord> saved = ArgumentCaptor.forClass(GiftNoteRecord.class);
        verify(notes).save(saved.capture());
        assertThat(saved.getValue().getNote()).isEqualTo("Leave by the desk");
        assertThat(response.orderStatus()).isEqualTo("CONFIRMED");
        assertThat(order.getStatus()).isEqualTo(Order.Status.CONFIRMED);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("250000.00");
        verify(orders, never()).save(any());
    }

    @Test
    void readingDoesNotSave() {
        UUID orderId = UUID.randomUUID();
        UUID customerId = UUID.randomUUID();
        Order order = order(orderId, customerId, Order.Status.CONFIRMED);
        when(notes.findAllByCustomerIdOrderByCreatedAtAscIdAsc(customerId))
                .thenReturn(List.of(row(orderId, customerId, "Leave by the desk")));
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        assertThat(service().mine(customerId)).extracting(GiftNoteResponse::note).containsExactly("Leave by the desk");
        assertThat(service().mine(null)).isEmpty();
        assertThat(order.getStatus()).isEqualTo(Order.Status.CONFIRMED);
        verify(notes, never()).save(any());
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

    private static GiftNoteRecord row(UUID orderId, UUID customerId, String note) {
        GiftNoteRecord row = new GiftNoteRecord();
        row.setId(UUID.randomUUID());
        row.setOrderId(orderId);
        row.setCustomerId(customerId);
        row.setNote(note);
        row.setCreatedAt(Instant.parse("2026-12-31T08:00:00Z"));
        return row;
    }
}
