package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.OrderView;
import com.orderprocessing.webui.dto.PageResponse;
import com.orderprocessing.webui.shop.ShipAddressGapDesk;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FulfillmentGapPageTest {
    @Test
    void thePageListsAMissingAddressAndDoesNotShip() {
        AuthenticatedPlatformClient client = mock(AuthenticatedPlatformClient.class);
        OrderView missing = new OrderView(UUID.randomUUID(), UUID.randomUUID(), "CONFIRMED", BigDecimal.ONE, null,
                List.of(), Instant.now(), Instant.now(), false, null);
        when(client.adminOrders(0, 50, "", "")).thenReturn(new PageResponse<>(List.of(missing), 0, 50, 1, 1, true, true));
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(new FulfillmentGapController(client).desk(model)).isEqualTo("admin/orders/gaps");
        assertThat(((ShipAddressGapDesk) model.getAttribute("gaps")).lines()).hasSize(1);
        verify(client, never()).shipOrder(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }
}
