package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.InventoryView;
import com.orderprocessing.webui.dto.OrderView;
import com.orderprocessing.webui.dto.PageResponse;
import com.orderprocessing.webui.dto.ProductView;
import com.orderprocessing.webui.shop.OperatorReadiness;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/readiness")
@PreAuthorize("hasRole('ADMIN')")
public class OperatorReadinessController {
    private final AuthenticatedPlatformClient client;

    public OperatorReadinessController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String desk(Model model) {
        PageResponse<InventoryView> inventory = client.inventory(0, 50, "");
        PageResponse<ProductView> products = client.adminProducts(0, 50, "");
        PageResponse<OrderView> orders = client.adminOrders(0, 50, "", "");
        model.addAttribute("readiness", OperatorReadiness.from(
                content(inventory), content(products), content(orders)));
        model.addAttribute("notice", "This page does not receive stock, upload a picture, ship an order, or move money.");
        return "admin/readiness/index";
    }

    private static <T> List<T> content(PageResponse<T> page) {
        return page == null ? List.of() : page.content();
    }
}
