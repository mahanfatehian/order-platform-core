package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.InvoiceCopyPageView;
import com.orderprocessing.webui.dto.InvoiceCopyView;
import com.orderprocessing.webui.shop.InvoiceCopyDesk;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InvoiceCopyPageTest {
    @Test
    void thePageShowsTheStoredCopyAndDoesNotIssue() {
        AuthenticatedPlatformClient client = mock(AuthenticatedPlatformClient.class);
        when(client.invoiceCopies()).thenReturn(new InvoiceCopyPageView(
                List.of(new InvoiceCopyView(UUID.randomUUID(), 1000L, 1000, 100L, 1100L)), false));
        ExtendedModelMap model = new ExtendedModelMap();

        String view = new InvoiceCopyController(client).desk(model);

        assertThat(view).isEqualTo("admin/invoices/index");
        assertThat(((InvoiceCopyDesk) model.getAttribute("desk")).lines()).hasSize(1);
        verify(client).invoiceCopies();
    }
}
