package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.shop.CarrierRejectionDesk;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/carrier-rejections")
@PreAuthorize("hasRole('ADMIN')")
public class CarrierRejectionPageController {
    @GetMapping
    public String desk(Model model) {
        model.addAttribute("desk", new CarrierRejectionDesk(List.of(), false));
        return "admin/carrier/index";
    }
}
