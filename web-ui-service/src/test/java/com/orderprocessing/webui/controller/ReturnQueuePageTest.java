package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.PageResponse;
import com.orderprocessing.webui.dto.ReturnQueueView;
import com.orderprocessing.webui.shop.CustomerReturn;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReturnQueuePageTest {
    @Mock AuthenticatedPlatformClient client;
    @InjectMocks WarehouseController warehouse;

    @Test
    void theWarehousePageListsRequestedReturnsAndDoesNotAcceptThem() {
        UUID orderId = UUID.fromString("44444444-4444-4444-4444-444444444444");
        when(client.fulfillmentOrders(anyInt(), anyInt(), org.mockito.ArgumentMatchers.eq("CONFIRMED")))
                .thenReturn(PageResponse.empty(0, 20));
        when(client.requestedReturns()).thenReturn(List.of(new ReturnQueueView(
                UUID.randomUUID(), orderId, Instant.parse("2026-11-04T09:00:00Z"), "DELIVERED")));
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(warehouse.dashboard(0, model)).isEqualTo("admin/warehouse/index");

        @SuppressWarnings("unchecked")
        List<ReturnQueueView> rows = (List<ReturnQueueView>) model.get("requestedReturns");
        assertThat(rows).extracting(ReturnQueueView::orderId).containsExactly(orderId);
        assertThat(rows).extracting(ReturnQueueView::orderStatus).containsExactly("DELIVERED");
        verify(client, never()).acceptReturn(any());
        verify(client, never()).rejectReturn(any());
    }

    @Test
    void anEmptyQueueIsShownRatherThanInvented() {
        when(client.fulfillmentOrders(anyInt(), anyInt(), org.mockito.ArgumentMatchers.eq("CONFIRMED")))
                .thenReturn(PageResponse.empty(0, 20));
        when(client.requestedReturns()).thenReturn(null);
        ExtendedModelMap model = new ExtendedModelMap();

        warehouse.dashboard(0, model);

        assertThat(model.get("requestedReturns")).isEqualTo(List.of());
    }
}
