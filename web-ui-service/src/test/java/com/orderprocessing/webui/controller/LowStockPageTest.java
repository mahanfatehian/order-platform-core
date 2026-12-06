package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.InventoryView;
import com.orderprocessing.webui.dto.PageResponse;
import com.orderprocessing.webui.shop.LowStockDesk;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LowStockPageTest {
    @Test
    void thePageListsLowStockAndDoesNotReceive() {
        AuthenticatedPlatformClient client = mock(AuthenticatedPlatformClient.class);
        when(client.inventory(0, 50, "")).thenReturn(new PageResponse<>(List.of(
                new InventoryView(UUID.randomUUID(), "Bolt", "B", 2, 0, 2, Instant.now())), 0, 50, 1, 1, true, true));
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(new LowStockController(client).desk(model)).isEqualTo("admin/stock/low");
        assertThat(((LowStockDesk) model.getAttribute("desk")).lines()).hasSize(1);
        verify(client, never()).receiveStock(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.anyInt(),
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }
}
