package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.ReorderPointView;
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
@RequestMapping("/admin/reorder-points")
@PreAuthorize("hasRole('ADMIN')")
public class ReorderPointDeskController {
    private final AuthenticatedPlatformClient client;

    public ReorderPointDeskController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<ReorderPointView> points = client.reorderPoints();
        model.addAttribute("points", points == null ? List.of() : points);
        return "admin/reorder-points";
    }

    @PostMapping
    public String set(@RequestParam UUID productId, @RequestParam String units, RedirectAttributes redirect) {
        try {
            client.setReorderPoint(productId, units);
            redirect.addFlashAttribute("success", "Reorder point saved. Quantity was not changed.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error", "The point was not saved. Use 1 to 30 units, not a price.");
        }
        return "redirect:/admin/reorder-points";
    }
}
