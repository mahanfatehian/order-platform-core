package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.shop.InvoiceCopyDesk;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/invoices")
@PreAuthorize("hasRole('ADMIN')")
public class InvoiceCopyController {
    @GetMapping
    public String desk(Model model) {
        model.addAttribute("desk", new InvoiceCopyDesk(List.of(), false));
        return "admin/invoices/index";
    }
}
