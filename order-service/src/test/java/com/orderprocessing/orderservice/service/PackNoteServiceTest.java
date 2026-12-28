package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.PackNoteResponse;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.model.PackNoteRecord;
import com.orderprocessing.orderservice.repository.OrderRepository;
import com.orderprocessing.orderservice.repository.PackNoteRepository;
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
class PackNoteServiceTest {
    @Mock private OrderRepository orders;
    @Mock private PackNoteRepository notes;

    private PackNoteService service() {
        return new PackNoteService(orders, notes);
    }

    @Test
    void aShippedOrderDoesNotStoreANoteOrChangeStatus() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.SHIPPED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service().store(orderId, "Leave upright"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A pack note is stored only while the order is confirmed or packaged.");
        assertThat(order.getStatus()).isEqualTo(Order.Status.SHIPPED);
        verify(notes, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void theSameNoteDoesNotSaveAgain() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.PACKAGED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        PackNoteRecord existing = note(orderId, "Leave upright", Instant.parse("2026-12-28T01:00:00Z"));
        when(notes.findById(orderId)).thenReturn(Optional.of(existing));

        PackNoteResponse response = service().store(orderId, "  Leave upright  ");

        assertThat(response.note()).isEqualTo("Leave upright");
        assertThat(response.orderStatus()).isEqualTo("PACKAGED");
        assertThat(order.getStatus()).isEqualTo(Order.Status.PACKAGED);
        verify(notes, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void aDifferentSecondNoteIsRefused() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.CONFIRMED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(notes.findById(orderId)).thenReturn(Optional.of(note(orderId, "First", Instant.parse("2026-12-28T01:00:00Z"))));

        assertThatThrownBy(() -> service().store(orderId, "Second"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A pack note is stored once.");
        assertThat(order.getStatus()).isEqualTo(Order.Status.CONFIRMED);
        verify(notes, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void aConfirmedOrderStoresOneNoteWithoutPacking() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.CONFIRMED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(notes.findById(orderId)).thenReturn(Optional.empty());

        PackNoteResponse response = service().store(orderId, "This side up");

        ArgumentCaptor<PackNoteRecord> saved = ArgumentCaptor.forClass(PackNoteRecord.class);
        verify(notes).save(saved.capture());
        assertThat(saved.getValue().getNote()).isEqualTo("This side up");
        assertThat(response.orderStatus()).isEqualTo("CONFIRMED");
        assertThat(order.getStatus()).isEqualTo(Order.Status.CONFIRMED);
        verify(orders, never()).save(any());
    }

    @Test
    void readingDoesNotSaveTheOrder() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.PACKAGED);
        when(notes.findAllByOrderByCreatedAtDescOrderIdAsc())
                .thenReturn(List.of(note(orderId, "Glass", Instant.parse("2026-12-28T01:10:00Z"))));
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        List<PackNoteResponse> rows = service().list();

        assertThat(rows).extracting(PackNoteResponse::orderStatus).containsExactly("PACKAGED");
        verify(notes, never()).save(any());
        verify(orders, never()).save(any());
    }

    private static Order order(UUID id, Order.Status status) {
        Order order = new Order();
        order.setId(id);
        order.setStatus(status);
        order.setTotalAmount(new BigDecimal("1000.00"));
        return order;
    }

    private static PackNoteRecord note(UUID orderId, String text, Instant createdAt) {
        PackNoteRecord row = new PackNoteRecord();
        row.setOrderId(orderId);
        row.setNote(text);
        row.setCreatedAt(createdAt);
        return row;
    }
}
