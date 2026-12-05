package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.shop.InvoiceCopyDesk;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import static org.assertj.core.api.Assertions.assertThat;

class InvoiceCopyPageTest {
    @Test
    void thePageStartsEmptyAndDoesNotIssue() {
        ExtendedModelMap model = new ExtendedModelMap();

        String view = new InvoiceCopyController().desk(model);

        assertThat(view).isEqualTo("admin/invoices/index");
        InvoiceCopyDesk desk = (InvoiceCopyDesk) model.getAttribute("desk");
        assertThat(desk.empty()).isTrue();
        assertThat(desk.truncated()).isFalse();
    }
}
