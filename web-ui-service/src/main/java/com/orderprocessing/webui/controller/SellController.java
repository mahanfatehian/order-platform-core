package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.shop.MerchantSale;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SellController {
    @GetMapping("/admin/sell")
    @PreAuthorize("hasRole('ADMIN')")
    public String sell(Model model) {
        model.addAttribute("steps", MerchantSale.steps());
        model.addAttribute("gatewayId", "iran-sandbox");
        model.addAttribute("companyGatewayId", "iran-company");
        return "admin/sell";
    }
}
