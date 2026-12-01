package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.ReconciliationReportView;
import com.orderprocessing.webui.dto.ReconciliationRowView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReconciliationDeskControllerTest {
    @Mock AuthenticatedPlatformClient client;
    @InjectMocks ReconciliationDeskController controller;

    @Test
    void thePageShowsRowsAndDoesNotRun() {
        ReconciliationRowView row = new ReconciliationRowView(
                UUID.randomUUID(), UUID.randomUUID(), "CONFIRMED", "CAPTURE_OWED");
        when(client.reconciliation()).thenReturn(new ReconciliationReportView(List.of(row)));
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(controller.desk(model)).isEqualTo("admin/reconciliation/index");

        assertThat(model.get("rows")).isEqualTo(List.of(row));
        verify(client, never()).runReconciliation();
        verify(client, never()).packOrder(org.mockito.ArgumentMatchers.any());
        verify(client, never()).shipOrder(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
        assertThat(ReconciliationDeskController.class.getAnnotation(PreAuthorize.class).value())
                .isEqualTo("hasRole('ADMIN')");
    }

    @Test
    void runFlashesHowManyTheExistingJobActedOn() {
        when(client.runReconciliation()).thenReturn(3);
        RedirectAttributesModelMap redirect = new RedirectAttributesModelMap();

        assertThat(controller.run(redirect)).isEqualTo("redirect:/admin/reconciliation");

        assertThat(redirect.getFlashAttributes().get("success")).isEqualTo("Acted on 3 open holds.");
        verify(client).runReconciliation();
        verify(client, never()).reconciliation();
    }
}
