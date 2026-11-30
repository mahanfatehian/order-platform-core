package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.ReturnView;
import com.orderprocessing.webui.exception.BackendClientException;
import com.orderprocessing.webui.shop.CustomerReturn;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.ui.ExtendedModelMap;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderReturnStatusTest {
    @Mock AuthenticatedPlatformClient client;
    @InjectMocks OrderPageController controller;

    @Test
    void aRecordedReturnIsShownAndASecondRequestIsNotSent() {
        UUID id = UUID.randomUUID();
        when(client.order(id)).thenReturn(null);
        when(client.orderHistory(id)).thenReturn(List.of());
        when(client.orderReturn(id)).thenReturn(new ReturnView(UUID.randomUUID(), id, "REQUESTED", "DELIVERED", null));
        ExtendedModelMap model = new ExtendedModelMap();

        controller.detail(id, model);

        CustomerReturn status = (CustomerReturn) model.get("returnStatus");
        assertThat(status.status()).isEqualTo("REQUESTED");
        assertThat(status.sentence()).contains("does not refund");
        verify(client, never()).requestReturn(id);
        verify(client, never()).acceptReturn(id);
    }

    @Test
    void aMissingReturnLeavesTheRequestControlAvailable() {
        UUID id = UUID.randomUUID();
        when(client.order(id)).thenReturn(null);
        when(client.orderHistory(id)).thenReturn(List.of());
        when(client.orderReturn(id)).thenThrow(new BackendClientException(
                HttpStatus.NOT_FOUND, "RESOURCE_NOT_FOUND", "missing", Map.of()));
        ExtendedModelMap model = new ExtendedModelMap();

        controller.detail(id, model);

        assertThat(model.get("returnStatus")).isNull();
        verify(client, never()).requestReturn(id);
    }
}
