package com.orderprocessing.orderservice.controller;

import com.orderprocessing.orderservice.service.StatusHistoryPage;
import com.orderprocessing.orderservice.service.StatusHistoryService;
import com.orderprocessing.orderservice.service.StatusHistoryView;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StatusHistoryControllerTest {
    @Test
    void theReadReturnsThePage() {
        StatusHistoryService history = mock(StatusHistoryService.class);
        StatusHistoryPage page = new StatusHistoryPage(List.of(
                new StatusHistoryView(UUID.randomUUID(), "CONFIRMED", "PACKAGED", "WAREHOUSE", Instant.now())), false);
        when(history.latest()).thenReturn(page);

        assertThat(new StatusHistoryController(history).latest()).isSameAs(page);
        verify(history).latest();
    }
}
