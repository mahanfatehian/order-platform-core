package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.shop.OperatorLink;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OperatorDeskPageTest {
    @Test
    void theMapListsReadsAndDoesNotClaimALaunch() {
        ExtendedModelMap model = new ExtendedModelMap();

        assertThat(new OperatorDeskController().desks(model)).isEqualTo("admin/desks/index");
        @SuppressWarnings("unchecked")
        List<OperatorLink> desks = (List<OperatorLink>) model.getAttribute("desks");
        assertThat(desks).extracting(OperatorLink::path).contains("/admin/low-stock", "/admin/readiness");
        assertThat(desks).allMatch(desk -> !desk.rule().toLowerCase().contains("now live"));
    }
}
