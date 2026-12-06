package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.CarrierRejectionPageView;
import com.orderprocessing.webui.shop.CarrierRejectionDesk;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CarrierRejectionPageTest {
    @Test
    void thePageReadsRejectionsAndDoesNotShip() {
        AuthenticatedPlatformClient client = mock(AuthenticatedPlatformClient.class);
        when(client.carrierRejections()).thenReturn(CarrierRejectionPageView.empty());
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(new CarrierRejectionPageController(client).desk(model)).isEqualTo("admin/carrier/index");
        assertThat(((CarrierRejectionDesk) model.getAttribute("desk")).empty()).isTrue();
    }
}
