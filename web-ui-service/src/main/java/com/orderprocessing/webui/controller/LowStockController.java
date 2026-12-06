package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.PageResponse;
import com.orderprocessing.webui.shop.LowStockDesk;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/low-stock")
@PreAuthorize("hasRole('ADMIN')")
public class LowStockController {
    private final AuthenticatedPlatformClient client;

    public LowStockController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String desk(Model model) {
        PageResponse<com.orderprocessing.webui.dto.InventoryView> inventory = client.inventory(0, 50, "");
        model.addAttribute("desk", LowStockDesk.from(inventory == null ? null : inventory.content()));
        return "admin/stock/low";
    }
}
