package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.shop.CarrierRejectionMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/carrier-rejections")
@PreAuthorize("hasRole('ADMIN')")
public class CarrierRejectionPageController {
    private final AuthenticatedPlatformClient client;

    public CarrierRejectionPageController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String desk(Model model) {
        model.addAttribute("desk", CarrierRejectionMapper.toDesk(client.carrierRejections()));
        return "admin/carrier/index";
    }
}
