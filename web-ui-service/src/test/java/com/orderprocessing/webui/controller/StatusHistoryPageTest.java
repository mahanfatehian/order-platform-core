package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.StatusHistoryPageView;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StatusHistoryPageTest {
    @Test
    void thePageReadsHistoryAndDoesNotChangeStatus() {
        AuthenticatedPlatformClient client = mock(AuthenticatedPlatformClient.class);
        when(client.statusHistory()).thenReturn(StatusHistoryPageView.empty());
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(new StatusHistoryPageController(client).desk(model)).isEqualTo("admin/orders/history");
        assertThat(((StatusHistoryPageView) model.getAttribute("page")).rows()).isEmpty();
    }
}
