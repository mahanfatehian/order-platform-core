package com.orderprocessing.orderservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.orderprocessing.kafkacommon.config.KafkaTopicNames;
import com.orderprocessing.orderservice.client.WalletLedgerClient;
import com.orderprocessing.orderservice.dto.ReturnQueueRow;
import com.orderprocessing.orderservice.dto.ReturnResponse;
import com.orderprocessing.orderservice.exception.ForbiddenOperationException;
import com.orderprocessing.orderservice.exception.ResourceNotFoundException;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.model.OrderReturn;
import com.orderprocessing.orderservice.model.ReturnStatus;
import com.orderprocessing.orderservice.repository.OrderRepository;
import com.orderprocessing.orderservice.repository.OrderReturnRepository;
import com.orderprocessing.orderservice.repository.OutboxEventRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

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
class ReturnQueueTest {
    @Mock OrderRepository orders;
    @Mock OrderReturnRepository returns;
    @Mock WalletLedgerClient wallet;
    @Mock OutboxEventRepository outbox;

    ReturnService service;
    UUID owner = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
    UUID other = UUID.fromString("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb");

    @BeforeEach
    void setUp() {
        service = new ReturnService(orders, returns, wallet, outbox,
                new ObjectMapper().findAndRegisterModules(), new KafkaTopicNames("orders.v2", "stores.v2"));
    }

    @Test
    void theQueueListsOnlyRequestedDeliveredOrdersOldestFirstAndDoesNotRefund() {
        Order older = delivered(UUID.fromString("11111111-1111-1111-1111-111111111111"));
        Order newer = delivered(UUID.fromString("22222222-2222-2222-2222-222222222222"));
        Order shipped = delivered(UUID.fromString("33333333-3333-3333-3333-333333333333"));
        shipped.setStatus(Order.Status.SHIPPED);
        OrderReturn first = row(older, Instant.parse("2026-11-01T08:00:00Z"), ReturnStatus.REQUESTED);
        OrderReturn second = row(newer, Instant.parse("2026-11-02T08:00:00Z"), ReturnStatus.REQUESTED);
        OrderReturn accepted = row(delivered(UUID.randomUUID()), Instant.parse("2026-10-01T08:00:00Z"), ReturnStatus.ACCEPTED);
        OrderReturn notDelivered = row(shipped, Instant.parse("2026-11-01T09:00:00Z"), ReturnStatus.REQUESTED);
        when(returns.findByStatusOrderByRequestedAtAsc(org.mockito.ArgumentMatchers.eq(ReturnStatus.REQUESTED), any(Pageable.class)))
                .thenReturn(List.of(first, notDelivered, second, accepted));
        when(orders.findById(older.getId())).thenReturn(Optional.of(older));
        when(orders.findById(newer.getId())).thenReturn(Optional.of(newer));
        when(orders.findById(shipped.getId())).thenReturn(Optional.of(shipped));

        List<ReturnQueueRow> queue = service.requested();

        assertThat(queue).extracting(ReturnQueueRow::orderId).containsExactly(older.getId(), newer.getId());
        assertThat(queue).extracting(ReturnQueueRow::orderStatus).containsOnly("DELIVERED");
        assertThat(queue.get(0).requestedAt()).isBefore(queue.get(1).requestedAt());
        assertThat(older.getStatus()).isEqualTo(Order.Status.DELIVERED);
        verify(wallet, never()).refundCapture(any(), any(), any());
        verify(returns, never()).save(any());
        verify(outbox, never()).save(any());
    }

    @Test
    void aMissingQueueIsEmpty() {
        when(returns.findByStatusOrderByRequestedAtAsc(org.mockito.ArgumentMatchers.eq(ReturnStatus.REQUESTED), any(Pageable.class)))
                .thenReturn(List.of());

        assertThat(service.requested()).isEmpty();
        verify(wallet, never()).refundCapture(any(), any(), any());
    }

    @Test
    void theOwnerCanReadARecordedReturnWithoutASecondRefund() {
        Order order = delivered(UUID.randomUUID());
        order.setUserId(owner);
        OrderReturn row = row(order, Instant.parse("2026-11-03T08:00:00Z"), ReturnStatus.REQUESTED);
        when(orders.findById(order.getId())).thenReturn(Optional.of(order));
        when(returns.findByOrderId(order.getId())).thenReturn(Optional.of(row));

        ReturnResponse response = service.owned(order.getId(), owner);

        assertThat(response.status()).isEqualTo("REQUESTED");
        assertThat(response.orderStatus()).isEqualTo("DELIVERED");
        verify(wallet, never()).refundCapture(any(), any(), any());
        verify(returns, never()).save(any());
    }

    @Test
    void anotherCustomerCannotReadTheReturn() {
        Order order = delivered(UUID.randomUUID());
        order.setUserId(owner);
        when(orders.findById(order.getId())).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service.owned(order.getId(), other))
                .isInstanceOf(ForbiddenOperationException.class);
        verify(returns, never()).findByOrderId(any());
        verify(wallet, never()).refundCapture(any(), any(), any());
    }

    @Test
    void aMissingReturnIsNotAnErrorThatRefunds() {
        Order order = delivered(UUID.randomUUID());
        order.setUserId(owner);
        when(orders.findById(order.getId())).thenReturn(Optional.of(order));
        when(returns.findByOrderId(order.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.owned(order.getId(), owner))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(wallet, never()).refundCapture(any(), any(), any());
    }

    private Order delivered(UUID id) {
        Order order = new Order();
        order.setId(id);
        order.setUserId(owner);
        order.setStatus(Order.Status.DELIVERED);
        order.setItems(new java.util.ArrayList<>());
        return order;
    }

    private OrderReturn row(Order order, Instant requestedAt, ReturnStatus status) {
        OrderReturn row = new OrderReturn();
        row.setId(UUID.randomUUID());
        row.setOrderId(order.getId());
        row.setUserId(order.getUserId());
        row.setStatus(status);
        row.setRequestedAt(requestedAt);
        return row;
    }
}
