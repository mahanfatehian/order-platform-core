package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.PlatformClient;
import com.orderprocessing.webui.config.WebUiProperties;
import com.orderprocessing.webui.shop.MailKindDesk;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MailKindPageTest {
    @Test
    void anUnconfiguredDeskShowsZerosAndDoesNotCallTheMailService() {
        PlatformClient client = mock(PlatformClient.class);
        WebUiProperties properties = new WebUiProperties();
        ExtendedModelMap model = new ExtendedModelMap();

        String view = new MailKindPageController(client, properties).desk(model);

        assertThat(view).isEqualTo("admin/mail/kinds");
        assertThat(((MailKindDesk) model.getAttribute("desk")).failed()).isZero();
        verify(client, never()).mailKinds();
    }
}
