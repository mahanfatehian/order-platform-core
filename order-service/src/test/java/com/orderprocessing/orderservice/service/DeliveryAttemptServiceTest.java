package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.DeliveryAttemptResponse;
import com.orderprocessing.orderservice.model.DeliveryAttemptRecord;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.repository.DeliveryAttemptRepository;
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
class DeliveryAttemptServiceTest {
    @Mock private OrderRepository orders;
    @Mock private DeliveryAttemptRepository attempts;

    private DeliveryAttemptService service() {
        return new DeliveryAttemptService(orders, attempts);
    }

    @Test
    void aDeliveredOrderDoesNotRecordAnAttempt() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.DELIVERED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service().record(orderId, "Already there"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A delivery attempt is recorded only while the order is shipped.");
        assertThat(order.getStatus()).isEqualTo(Order.Status.DELIVERED);
        verify(attempts, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void aFourthAttemptIsRefusedAndStatusStaysShipped() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.SHIPPED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(attempts.countByOrderId(orderId)).thenReturn(3);

        assertThatThrownBy(() -> service().record(orderId, "No one home"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shipped order keeps at most three delivery attempts.");
        assertThat(order.getStatus()).isEqualTo(Order.Status.SHIPPED);
        verify(attempts, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void aShippedOrderRecordsTheReasonWithoutChangingStatus() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.SHIPPED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(attempts.countByOrderId(orderId)).thenReturn(1);

        DeliveryAttemptResponse response = service().record(orderId, "  Gate locked  ");

        ArgumentCaptor<DeliveryAttemptRecord> saved = ArgumentCaptor.forClass(DeliveryAttemptRecord.class);
        verify(attempts).save(saved.capture());
        assertThat(saved.getValue().getReason()).isEqualTo("Gate locked");
        assertThat(saved.getValue().getOrderId()).isEqualTo(orderId);
        assertThat(response.orderStatus()).isEqualTo("SHIPPED");
        assertThat(order.getStatus()).isEqualTo(Order.Status.SHIPPED);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("1000.00");
        verify(orders, never()).save(any());
    }

    @Test
    void readingDoesNotSaveTheOrder() {
        UUID orderId = UUID.randomUUID();
        Order order = order(orderId, Order.Status.SHIPPED);
        DeliveryAttemptRecord row = new DeliveryAttemptRecord();
        row.setId(UUID.randomUUID());
        row.setOrderId(orderId);
        row.setReason("No one home");
        row.setCreatedAt(Instant.parse("2026-12-28T08:00:00Z"));
        when(attempts.findAllByOrderByCreatedAtAscIdAsc()).thenReturn(List.of(row));
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        List<DeliveryAttemptResponse> rows = service().list();

        assertThat(rows).extracting(DeliveryAttemptResponse::reason).containsExactly("No one home");
        assertThat(rows.getFirst().orderStatus()).isEqualTo("SHIPPED");
        verify(attempts, never()).save(any());
        verify(orders, never()).save(any());
    }

    private static Order order(UUID id, Order.Status status) {
        Order order = new Order();
        order.setId(id);
        order.setStatus(status);
        order.setTotalAmount(new BigDecimal("1000.00"));
        return order;
    }
}
