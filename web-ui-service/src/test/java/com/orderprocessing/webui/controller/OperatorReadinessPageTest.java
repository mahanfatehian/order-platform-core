package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.PageResponse;
import com.orderprocessing.webui.shop.OperatorReadiness;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OperatorReadinessPageTest {
    @Test
    void thePageReadsGapsAndDoesNotMoveMoney() {
        AuthenticatedPlatformClient client = mock(AuthenticatedPlatformClient.class);
        when(client.inventory(0, 50, "")).thenReturn(PageResponse.empty(0, 50));
        when(client.adminProducts(0, 50, "")).thenReturn(PageResponse.empty(0, 50));
        when(client.adminOrders(0, 50, "", "")).thenReturn(PageResponse.empty(0, 50));
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(new OperatorReadinessController(client).desk(model)).isEqualTo("admin/readiness/index");
        assertThat(((OperatorReadiness) model.getAttribute("readiness")).clear()).isTrue();
        assertThat(model.getAttribute("notice")).asString().contains("does not");
    }
}
