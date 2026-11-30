package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.OrderView;
import com.orderprocessing.webui.fulfillment.HandoffSheet;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.lang.reflect.RecordComponent;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HandoffSheetTest {
    @Mock AuthenticatedPlatformClient client;
    @InjectMocks DeliveryController controller;

    @Test
    void theSheetShowsTheStoredSnapshotAndDoesNotShip() {
        UUID id = UUID.fromString("22222222-2222-2222-2222-222222222222");
        when(client.fulfillmentOrder(id)).thenReturn(order(id, "TRACK-9"));
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(controller.sheet(id, model, new RedirectAttributesModelMap()))
                .isEqualTo("admin/delivery/sheet");

        HandoffSheet sheet = (HandoffSheet) model.get("sheet");
        assertThat(sheet.orderId()).isEqualTo(id);
        assertThat(sheet.trackingReference()).isEqualTo("TRACK-9");
        assertThat(sheet.shipTo().shipRecipient()).isEqualTo("Ada Lovelace");
        assertThat(sheet.shipTo().shipLine1()).isEqualTo("12 Enghelab");
        assertThat(sheet.shipTo().shipCity()).isEqualTo("Tehran");
        assertThat(sheet.shipTo().shipRegion()).isEqualTo("Tehran");
        assertThat(sheet.shipTo().shipPostalCode()).isEqualTo("1136912345");
        assertThat(sheet.shipTo().shipPhone()).isEqualTo("02112345678");
        assertThat(sheet.shipTo().shipCountry()).isEqualTo("IR");
        assertThat(HandoffSheet.class.getRecordComponents())
                .extracting(RecordComponent::getName)
                .doesNotContain("rateBps", "price", "carrierPrice");
        verify(client, never()).shipOrder(any(), any());
        verify(client, never()).deliverOrder(any());
        verify(client, never()).addresses();
        verify(client, never()).address(any());
        assertThat(DeliveryController.class.getAnnotation(PreAuthorize.class).value())
                .isEqualTo("hasRole('DELIVERY')");
    }

    private static OrderView order(UUID id, String tracking) {
        return new OrderView(id, UUID.randomUUID(), "SHIPPED", new BigDecimal("21.00"), null,
                List.of(), Instant.parse("2026-11-01T10:00:00Z"), Instant.parse("2026-11-01T12:00:00Z"),
                false, tracking, null, null, null,
                "Ada Lovelace", "12 Enghelab", null, "Tehran", "Tehran", "1136912345", "02112345678", "IR",
                0, 0L);
    }
}
