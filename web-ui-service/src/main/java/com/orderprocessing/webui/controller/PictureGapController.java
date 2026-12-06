package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.PageResponse;
import com.orderprocessing.webui.shop.PictureGapDesk;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/picture-gaps")
@PreAuthorize("hasRole('ADMIN')")
public class PictureGapController {
    private final AuthenticatedPlatformClient client;

    public PictureGapController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String desk(Model model) {
        PageResponse<com.orderprocessing.webui.dto.ProductView> products = client.adminProducts(0, 50, "");
        model.addAttribute("desk", PictureGapDesk.from(products == null ? null : products.content()));
        return "admin/catalog/gaps";
    }
}
