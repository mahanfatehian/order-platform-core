package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.shop.OperatorNav;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@PreAuthorize("hasRole('ADMIN')")
public class OperatorDeskController {
    @GetMapping("/admin/desks")
    public String desks(Model model) {
        model.addAttribute("desks", OperatorNav.admin());
        return "admin/desks/index";
    }
}
