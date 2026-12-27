package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.SavedProductView;
import com.orderprocessing.webui.exception.BackendClientException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/account/saved")
@PreAuthorize("isAuthenticated()")
public class MySavedController {
    private final AuthenticatedPlatformClient client;

    public MySavedController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String shelf(Model model) {
        List<SavedProductView> saved = client.savedProducts();
        model.addAttribute("saved", saved == null ? List.of() : saved);
        return "orders/saved";
    }

    @PostMapping
    public String save(@RequestParam UUID productId, RedirectAttributes redirect) {
        try {
            client.saveProduct(productId);
            redirect.addFlashAttribute("success", "Saved for later. Saving did not charge the wallet.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error",
                    "The product was not saved. It must exist, be for sale, and have a picture.");
        }
        return "redirect:/account/saved";
    }

    @PostMapping("/{productId}/remove")
    public String remove(@PathVariable UUID productId, RedirectAttributes redirect) {
        try {
            client.removeSavedProduct(productId);
            redirect.addFlashAttribute("success", "Removed from saved. No charge was made.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error", "The product was not removed.");
        }
        return "redirect:/account/saved";
    }
}
