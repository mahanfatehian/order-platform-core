package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.ShelfLabelView;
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
@RequestMapping("/admin/shelf-labels")
@PreAuthorize("hasRole('ADMIN')")
public class ShelfLabelDeskController {
    private final AuthenticatedPlatformClient client;

    public ShelfLabelDeskController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<ShelfLabelView> labels = client.shelfLabels();
        model.addAttribute("labels", labels == null ? List.of() : labels);
        return "admin/shelf-labels";
    }

    @PostMapping
    public String set(@RequestParam UUID productId, @RequestParam String label, RedirectAttributes redirect) {
        try {
            client.setShelfLabel(productId, label);
            redirect.addFlashAttribute("success", "Shelf label saved. The price was not changed.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error", "The label was not saved. Do not use a price word or a card number.");
        }
        return "redirect:/admin/shelf-labels";
    }
}
