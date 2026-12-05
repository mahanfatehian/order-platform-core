package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.shop.MailKindDesk;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import static org.assertj.core.api.Assertions.assertThat;

class MailKindPageTest {
    @Test
    void thePageShowsFiveZeroCountsAndDoesNotRetry() {
        ExtendedModelMap model = new ExtendedModelMap();

        String view = new MailKindPageController().desk(model);

        assertThat(view).isEqualTo("admin/mail/kinds");
        MailKindDesk desk = (MailKindDesk) model.getAttribute("desk");
        assertThat(desk.lines()).hasSize(5);
        assertThat(desk.failed()).isZero();
    }
}
