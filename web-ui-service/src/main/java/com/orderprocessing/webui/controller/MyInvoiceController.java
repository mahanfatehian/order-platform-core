package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.shop.InvoiceCopyMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/account/invoices")
@PreAuthorize("isAuthenticated()")
public class MyInvoiceController {
    private final AuthenticatedPlatformClient client;

    public MyInvoiceController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String desk(Model model) {
        model.addAttribute("desk", InvoiceCopyMapper.toDesk(client.myInvoiceCopies()));
        return "orders/invoices";
    }
}
