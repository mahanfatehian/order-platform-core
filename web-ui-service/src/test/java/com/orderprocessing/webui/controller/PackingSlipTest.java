package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.OrderItemView;
import com.orderprocessing.webui.dto.OrderView;
import com.orderprocessing.webui.fulfillment.PackingSlip;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PackingSlipTest {
    @Mock AuthenticatedPlatformClient client;
    @InjectMocks WarehouseController controller;

    @Test
    void theSlipModelContainsTheSnapshotAndDoesNotPack() {
        UUID id = UUID.fromString("11111111-1111-1111-1111-111111111111");
        when(client.fulfillmentOrder(id)).thenReturn(order(id));
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(controller.slip(id, model, new RedirectAttributesModelMap()))
                .isEqualTo("admin/warehouse/slip");

        PackingSlip slip = (PackingSlip) model.get("slip");
        assertThat(slip.orderId()).isEqualTo(id);
        assertThat(slip.lineNames()).containsExactly("Lamp", "Cord");
        assertThat(slip.lines()).extracting(PackingSlip.Line::quantity).containsExactly(2, 1);
        assertThat(slip.shipTo().shipRecipient()).isEqualTo("Ada Lovelace");
        assertThat(slip.shipTo().shipLine1()).isEqualTo("12 Enghelab");
        assertThat(slip.shipTo().shipCity()).isEqualTo("Tehran");
        assertThat(slip.shipTo().shipRegion()).isEqualTo("Tehran");
        assertThat(slip.shipTo().shipPostalCode()).isEqualTo("1136912345");
        assertThat(slip.shipTo().shipPhone()).isEqualTo("02112345678");
        assertThat(slip.shipTo().shipCountry()).isEqualTo("IR");
        verify(client, never()).packOrder(org.mockito.ArgumentMatchers.any());
        verify(client, never()).shipOrder(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
        verify(client, never()).addresses();
        verify(client, never()).address(org.mockito.ArgumentMatchers.any());
        assertThat(WarehouseController.class.getAnnotation(PreAuthorize.class).value())
                .isEqualTo("hasRole('WAREHOUSE')");
    }

    @Test
    void aPackagedOrderCanBeReprintedAndDoesNotPack() {
        UUID id = UUID.fromString("22222222-2222-2222-2222-222222222222");
        when(client.fulfillmentOrder(id)).thenReturn(packaged(id));
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(controller.reprint(id, model, new RedirectAttributesModelMap()))
                .isEqualTo("admin/warehouse/slip");

        PackingSlip slip = (PackingSlip) model.get("slip");
        assertThat(slip.orderId()).isEqualTo(id);
        verify(client).fulfillmentOrder(id);
        verify(client, never()).packOrder(org.mockito.ArgumentMatchers.any());
        verify(client, never()).shipOrder(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void theQueueStillAsksOnlyForConfirmed() {
        when(client.fulfillmentOrders(0, 20, "CONFIRMED")).thenReturn(
                new com.orderprocessing.webui.dto.PageResponse<>(List.of(), 0, 20, 0, 0, true, true));
        when(client.requestedReturns()).thenReturn(List.of());

        assertThat(controller.dashboard(0, new ExtendedModelMap())).isEqualTo("admin/warehouse/index");

        verify(client).fulfillmentOrders(0, 20, "CONFIRMED");
        verify(client, never()).fulfillmentOrders(0, 20, "PACKAGED");
        verify(client, never()).packOrder(org.mockito.ArgumentMatchers.any());
    }

    private static OrderView packaged(UUID id) {
        return new OrderView(id, UUID.randomUUID(), "PACKAGED", new BigDecimal("21.00"), null,
                List.of(), Instant.parse("2026-11-01T10:00:00Z"), Instant.parse("2026-11-01T10:00:00Z"),
                false, null, null, null, null,
                "Ada Lovelace", "12 Enghelab", null, "Tehran", "Tehran", "1136912345", "02112345678", "IR",
                0, 0L);
    }

    private static OrderView order(UUID id) {
        OrderItemView lamp = new OrderItemView(UUID.randomUUID(), UUID.randomUUID(), "Lamp",
                new BigDecimal("10.00"), 2, new BigDecimal("20.00"));
        OrderItemView cord = new OrderItemView(UUID.randomUUID(), UUID.randomUUID(), "Cord",
                new BigDecimal("1.00"), 1, new BigDecimal("1.00"));
        return new OrderView(id, UUID.randomUUID(), "CONFIRMED", new BigDecimal("21.00"), null,
                List.of(lamp, cord), Instant.parse("2026-11-01T10:00:00Z"), Instant.parse("2026-11-01T10:00:00Z"),
                true, null, null, null, null,
                "Ada Lovelace", "12 Enghelab", "Unit 4", "Tehran", "Tehran", "1136912345", "02112345678", "IR",
                0, 0L);
    }
}
