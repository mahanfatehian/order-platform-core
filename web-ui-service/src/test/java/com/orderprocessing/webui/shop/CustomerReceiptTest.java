package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.OrderItemView;
import com.orderprocessing.webui.dto.OrderView;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CustomerReceiptTest {
    @Test
    void aDeliveredOrderNamesGoodsTaxChargedAndTheCopiedWindow() {
        String receipt = CustomerReceipt.of(order("DELIVERED", "CAPTURED", 11_000L, 30));
        assertThat(receipt).contains("Delivered");
        assertThat(receipt).contains("10,000 rials");
        assertThat(receipt).contains("Charged 11,000 rials");
        assertThat(receipt).contains("does not change the order");
        assertThat(receipt).contains("30 days");
    }

    @Test
    void aHoldIsNotSpent() {
        assertThat(CustomerReceipt.of(order("PENDING", "HELD", 11_000L, 30))).contains("Not spent");
    }

    @Test
    void aShippedOrderIsNotDelivered() {
        assertThat(CustomerReceipt.status("SHIPPED")).contains("Not delivered");
    }

    @Test
    void anUnknownStatusIsNotInvented() {
        assertThat(CustomerReceipt.status("PAID")).contains("does not invent");
    }

    @Test
    void aCourierNoteIsPrintedAndDoesNotChangeTheOrder() {
        OrderView order = new OrderView(UUID.randomUUID(), UUID.randomUUID(), "CONFIRMED", BigDecimal.valueOf(11_000L),
                null, List.of(item()), Instant.now(), Instant.now(), false, null, UUID.randomUUID(), 11_000L,
                "CAPTURED", "A", "Street", null, "Tehran", null, null, null, "IR", 1000, 1_000L, 30, null,
                "Ring twice");
        String receipt = CustomerReceipt.of(order);
        assertThat(receipt).contains("Courier note: Ring twice. This receipt does not change the order.");
        assertThat(receipt).doesNotContain("$");
    }

    @Test
    void anIncompleteAddressIsNotInvented() {
        OrderView order = new OrderView(UUID.randomUUID(), UUID.randomUUID(), "CONFIRMED", BigDecimal.valueOf(11_000L),
                null, List.of(item()), Instant.now(), Instant.now(), false, null, UUID.randomUUID(), 11_000L,
                "CAPTURED", null, null, null, null, null, null, null, null, 1000, 1_000L, 30, null);
        assertThat(CustomerReceipt.of(order)).contains("incomplete");
    }

    @Test
    void aMismatchIsNamedAndNotRepaired() {
        OrderView order = new OrderView(UUID.randomUUID(), UUID.randomUUID(), "CONFIRMED", BigDecimal.valueOf(99L),
                null, List.of(item()), Instant.now(), Instant.now(), false, "TRK-1", UUID.randomUUID(), 99L,
                "CAPTURED", "A", "Street", null, "Tehran", null, null, null, "IR", 1000, 1_000L, null, null);
        String receipt = CustomerReceipt.of(order);
        assertThat(receipt).contains("does not repair");
        assertThat(receipt).contains("does not mark the order delivered");
    }

    private static OrderView order(String status, String tender, long charged, int days) {
        return new OrderView(UUID.randomUUID(), UUID.randomUUID(), status, BigDecimal.valueOf(charged), null,
                List.of(item()), Instant.now(), Instant.now(), false, null, UUID.randomUUID(), charged, tender,
                "A", "Street", null, "Tehran", null, null, null, "IR", 1000, 1_000L, days,
                "DELIVERED".equals(status) ? Instant.now() : null);
    }

    private static OrderItemView item() {
        return new OrderItemView(UUID.randomUUID(), UUID.randomUUID(), "Lamp", BigDecimal.valueOf(10_000L), 1,
                BigDecimal.valueOf(10_000L));
    }
}
