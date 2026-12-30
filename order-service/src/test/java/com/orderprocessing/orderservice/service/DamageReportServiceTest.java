package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.dto.DamageReportResponse;
import com.orderprocessing.orderservice.model.DamageReportRecord;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.repository.DamageReportRepository;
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
class DamageReportServiceTest {
    @Mock private OrderRepository orders;
    @Mock private DamageReportRepository reports;

    private DamageReportService service() {
        return new DamageReportService(orders, reports);
    }

    @Test
    void anotherCustomerCannotReport() {
        UUID orderId = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        Order order = order(orderId, owner, Order.Status.DELIVERED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service().report(UUID.randomUUID(), orderId, "Corner crushed"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A damage report is filed only by the customer who owns the order.");
        assertThat(order.getStatus()).isEqualTo(Order.Status.DELIVERED);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("1000.00");
        verify(reports, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void aShippedOrderIsNotReported() {
        UUID orderId = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        Order order = order(orderId, owner, Order.Status.SHIPPED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service().report(owner, orderId, "Corner crushed"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A damage report is filed only after delivery.");
        verify(reports, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void theSameReasonWritesNothing() {
        UUID orderId = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        Order order = order(orderId, owner, Order.Status.DELIVERED);
        DamageReportRecord existing = row(orderId, owner, "Corner crushed");
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(reports.findByOrderId(orderId)).thenReturn(Optional.of(existing));

        DamageReportResponse response = service().report(owner, orderId, "  Corner crushed  ");

        assertThat(response.reason()).isEqualTo("Corner crushed");
        assertThat(response.orderStatus()).isEqualTo("DELIVERED");
        assertThat(order.getTotalAmount()).isEqualByComparingTo("1000.00");
        verify(reports, never()).save(any());
        verify(orders, never()).save(any());
    }

    @Test
    void aDeliveredOrderStoresTheReasonWithoutARefund() {
        UUID orderId = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        Order order = order(orderId, owner, Order.Status.DELIVERED);
        when(orders.findById(orderId)).thenReturn(Optional.of(order));
        when(reports.findByOrderId(orderId)).thenReturn(Optional.empty());

        DamageReportResponse response = service().report(owner, orderId, "  Corner crushed  ");

        ArgumentCaptor<DamageReportRecord> saved = ArgumentCaptor.forClass(DamageReportRecord.class);
        verify(reports).save(saved.capture());
        assertThat(saved.getValue().getReason()).isEqualTo("Corner crushed");
        assertThat(saved.getValue().getCustomerId()).isEqualTo(owner);
        assertThat(response.orderStatus()).isEqualTo("DELIVERED");
        assertThat(order.getStatus()).isEqualTo(Order.Status.DELIVERED);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("1000.00");
        verify(orders, never()).save(any());
    }

    @Test
    void readingTheQueueDoesNotSave() {
        UUID orderId = UUID.randomUUID();
        UUID owner = UUID.randomUUID();
        when(reports.findAllByOrderByCreatedAtAscIdAsc()).thenReturn(List.of(row(orderId, owner, "Corner crushed")));
        when(orders.findById(orderId)).thenReturn(Optional.of(order(orderId, owner, Order.Status.DELIVERED)));

        assertThat(service().queue()).extracting(DamageReportResponse::reason).containsExactly("Corner crushed");
        verify(reports, never()).save(any());
        verify(orders, never()).save(any());
    }

    private static Order order(UUID id, UUID userId, Order.Status status) {
        Order order = new Order();
        order.setId(id);
        order.setUserId(userId);
        order.setStatus(status);
        order.setTotalAmount(new BigDecimal("1000.00"));
        return order;
    }

    private static DamageReportRecord row(UUID orderId, UUID customerId, String reason) {
        DamageReportRecord row = new DamageReportRecord();
        row.setId(UUID.randomUUID());
        row.setOrderId(orderId);
        row.setCustomerId(customerId);
        row.setReason(reason);
        row.setCreatedAt(Instant.parse("2026-12-30T08:00:00Z"));
        return row;
    }
}
