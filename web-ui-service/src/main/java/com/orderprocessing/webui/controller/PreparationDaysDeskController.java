package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.PreparationDaysView;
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
@RequestMapping("/admin/preparation-days")
@PreAuthorize("hasRole('ADMIN')")
public class PreparationDaysDeskController {
    private final AuthenticatedPlatformClient client;

    public PreparationDaysDeskController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<PreparationDaysView> waits = client.preparationDays();
        model.addAttribute("waits", waits == null ? List.of() : waits);
        return "admin/preparation-days";
    }

    @PostMapping
    public String set(@RequestParam UUID productId, @RequestParam String days, RedirectAttributes redirect) {
        try {
            client.setPreparationDays(productId, days);
            redirect.addFlashAttribute("success", "Preparation days saved. The price was not changed.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error", "The wait was not saved. Use 0 to 14 days, not a price.");
        }
        return "redirect:/admin/preparation-days";
    }
}
