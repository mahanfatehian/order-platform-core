package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.DamageReportView;
import com.orderprocessing.webui.exception.BackendClientException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/account/damage")
@PreAuthorize("isAuthenticated()")
public class MyDamageReportController {
    private final AuthenticatedPlatformClient client;

    public MyDamageReportController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<DamageReportView> reports = client.myDamageReports();
        model.addAttribute("reports", reports == null ? List.of() : reports);
        return "orders/damage";
    }

    @PostMapping
    public String report(@RequestParam UUID orderId, @RequestParam String reason, RedirectAttributes redirect) {
        try {
            client.reportDamage(orderId, reason);
            redirect.addFlashAttribute("success", "Report saved. The order was not refunded.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error",
                    "The report was not saved. It can be filed once, after delivery, and it cannot hold a card number.");
        }
        return "redirect:/account/damage";
    }
}
