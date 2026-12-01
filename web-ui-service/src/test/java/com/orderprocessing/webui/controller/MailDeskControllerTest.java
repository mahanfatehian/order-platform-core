package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.PlatformClient;
import com.orderprocessing.webui.config.WebUiProperties;
import com.orderprocessing.webui.dto.MailSendView;
import com.orderprocessing.webui.dto.PageResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.lang.reflect.RecordComponent;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MailDeskControllerTest {
    private static final String URL = "http://notification-service:8087";
    private static final String KEY = "test-only-notification-internal-key-0123456789";

    @Mock PlatformClient client;

    @Test
    void theDeskViewHasNoBodyAndNoRecipient() {
        assertThat(MailSendView.class.getRecordComponents())
                .extracting(RecordComponent::getName)
                .containsExactly("id", "eventId", "kind", "status", "attempts", "createdAt", "sentAt", "subject")
                .doesNotContain("body", "recipient");
    }

    @Test
    void anUnconfiguredDeskDoesNotCallNotificationService() {
        MailDeskController controller = controller(null, null);
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(controller.desk(0, model)).isEqualTo("admin/mail/index");

        assertThat(model.get("configured")).isEqualTo(false);
        verify(client, never()).mailSends(org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyInt());
        verify(client, never()).mailCounts();
        verify(client, never()).retryFailedMail();
    }

    @Test
    void aBlankKeyDoesNotCallRetry() {
        MailDeskController controller = controller(URL, "  ");
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        assertThat(controller.retry(redirect)).isEqualTo("redirect:/admin/mail");

        verify(client, never()).retryFailedMail();
        verify(client, never()).mailSends(org.mockito.ArgumentMatchers.anyInt(), org.mockito.ArgumentMatchers.anyInt());
        assertThat(redirect.getFlashAttributes().get("warning")).isEqualTo(MailDeskController.NOT_CONFIGURED);
    }

    @Test
    void aBlankUrlDoesNotCallRetry() {
        MailDeskController controller = controller("  ", KEY);
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        assertThat(controller.retry(redirect)).isEqualTo("redirect:/admin/mail");

        verify(client, never()).retryFailedMail();
    }

    @Test
    void aConfiguredDeskListsRowsAndRetryFlashesTheCount() {
        MailDeskController controller = controller(URL, KEY);
        MailSendView row = new MailSendView(UUID.randomUUID(), UUID.randomUUID(), "FAILED", "FAILED", 1,
                Instant.parse("2026-11-01T10:00:00Z"), null, "Order failed");
        when(client.mailSends(0, 20)).thenReturn(new PageResponse<>(List.of(row), 0, 20, 1, 1, true, true));
        when(client.mailCounts()).thenReturn(new com.orderprocessing.webui.dto.MailCountsView(3, 1));
        when(client.retryFailedMail()).thenReturn(2);
        ExtendedModelMap model = new ExtendedModelMap();
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        assertThat(controller.desk(0, model)).isEqualTo("admin/mail/index");
        assertThat(controller.retry(redirect)).isEqualTo("redirect:/admin/mail");

        assertThat(model.get("configured")).isEqualTo(true);
        @SuppressWarnings("unchecked")
        PageResponse<MailSendView> sends = (PageResponse<MailSendView>) model.get("sends");
        assertThat(sends.content()).containsExactly(row);
        assertThat(model.get("counts")).isEqualTo(new com.orderprocessing.webui.dto.MailCountsView(3, 1));
        assertThat(redirect.getFlashAttributes().get("success")).isEqualTo("Sent 2.");
        verify(client).retryFailedMail();
        assertThat(MailDeskController.class.getAnnotation(PreAuthorize.class).value()).isEqualTo("hasRole('ADMIN')");
    }

    private MailDeskController controller(String url, String key) {
        WebUiProperties properties = new WebUiProperties();
        properties.getServices().setNotificationUrl(url);
        properties.getServices().setNotificationInternalApiKey(key);
        return new MailDeskController(client, properties);
    }
}
