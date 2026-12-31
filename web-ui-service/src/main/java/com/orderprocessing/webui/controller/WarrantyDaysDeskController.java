package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.WarrantyDaysView;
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
@RequestMapping("/admin/warranties")
@PreAuthorize("hasRole('ADMIN')")
public class WarrantyDaysDeskController {
    private final AuthenticatedPlatformClient client;

    public WarrantyDaysDeskController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<WarrantyDaysView> warranties = client.warranties();
        model.addAttribute("warranties", warranties == null ? List.of() : warranties);
        return "admin/warranties";
    }

    @PostMapping
    public String set(@RequestParam UUID productId, @RequestParam String days, RedirectAttributes redirect) {
        try {
            client.setWarrantyDays(productId, days);
            redirect.addFlashAttribute("success", "Warranty days saved. The price was not changed.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error", "The warranty was not saved. Use 0 to 365 days, not a price.");
        }
        return "redirect:/admin/warranties";
    }
}
