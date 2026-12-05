package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.shop.CarrierRejectionDesk;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import static org.assertj.core.api.Assertions.assertThat;

class CarrierRejectionPageTest {
    @Test
    void thePageStartsEmptyAndDoesNotShip() {
        ExtendedModelMap model = new ExtendedModelMap();

        String view = new CarrierRejectionPageController().desk(model);

        assertThat(view).isEqualTo("admin/carrier/index");
        assertThat(((CarrierRejectionDesk) model.getAttribute("desk")).empty()).isTrue();
    }
}
