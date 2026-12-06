package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.InvoiceCopyPageView;
import com.orderprocessing.webui.shop.InvoiceCopyDesk;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class MyInvoicePageTest {
    @Test
    void theCustomerPageReadsOnlyTheirCopies() {
        AuthenticatedPlatformClient client = mock(AuthenticatedPlatformClient.class);
        when(client.myInvoiceCopies()).thenReturn(InvoiceCopyPageView.empty());
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(new MyInvoiceController(client).desk(model)).isEqualTo("orders/invoices");
        assertThat(((InvoiceCopyDesk) model.getAttribute("desk")).empty()).isTrue();
    }
}
