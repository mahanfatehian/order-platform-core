package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.TaxRateChangeView;
import com.orderprocessing.webui.dto.TaxRateView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ui.ExtendedModelMap;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaxRateHistoryPageTest {
    @Mock AuthenticatedPlatformClient client;
    @InjectMocks TaxDeskController controller;

    @Test
    void theDeskShowsHistoryNewestFirstAndDoesNotRewriteAnOrder() {
        when(client.taxRate()).thenReturn(new TaxRateView("IR", 2500));
        when(client.taxRateHistory()).thenReturn(List.of(
                new TaxRateChangeView(UUID.randomUUID(), "IR", 1000, 2500, null, Instant.parse("2026-11-02T10:00:00Z")),
                new TaxRateChangeView(UUID.randomUUID(), "IR", 0, 1000, null, Instant.parse("2026-11-01T10:00:00Z"))));
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(controller.desk(model)).isEqualTo("admin/tax/index");

        @SuppressWarnings("unchecked")
        List<TaxRateChangeView> history = (List<TaxRateChangeView>) model.get("history");
        assertThat(history).extracting(TaxRateChangeView::previousBps).containsExactly(1000, 0);
        assertThat(history).extracting(TaxRateChangeView::nextBps).containsExactly(2500, 1000);
        verify(client, org.mockito.Mockito.never()).packOrder(org.mockito.ArgumentMatchers.any());
    }
}
