package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.OrderView;
import com.orderprocessing.webui.dto.PageResponse;
import com.orderprocessing.webui.shop.ShipAddressGapDesk;
import com.orderprocessing.webui.shop.StatusTally;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/fulfillment-gaps")
@PreAuthorize("hasRole('ADMIN')")
public class FulfillmentGapController {
    private final AuthenticatedPlatformClient client;

    public FulfillmentGapController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String desk(Model model) {
        PageResponse<OrderView> orders = client.adminOrders(0, 50, "", "");
        List<OrderView> content = orders == null ? List.of() : orders.content();
        model.addAttribute("gaps", ShipAddressGapDesk.from(content));
        model.addAttribute("tally", StatusTally.from(content));
        return "admin/orders/gaps";
    }
}
