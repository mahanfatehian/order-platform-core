package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.CheckoutSheetView;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/checkout-sheets")
@PreAuthorize("hasRole('ADMIN')")
public class CheckoutSheetDeskController {
    private final AuthenticatedPlatformClient client;

    public CheckoutSheetDeskController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String desk(Model model) {
        List<CheckoutSheetView> sheets = client.adminCheckoutSheets();
        model.addAttribute("sheets", sheets == null ? List.of() : sheets);
        return "admin/checkout-sheets";
    }
}
