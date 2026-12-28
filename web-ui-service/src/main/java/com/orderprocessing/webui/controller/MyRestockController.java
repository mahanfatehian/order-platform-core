package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.RestockWatchView;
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
@RequestMapping("/account/restock")
@PreAuthorize("isAuthenticated()")
public class MyRestockController {
    private final AuthenticatedPlatformClient client;

    public MyRestockController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<RestockWatchView> watches = client.restockWatches();
        model.addAttribute("watches", watches == null ? List.of() : watches);
        return "orders/restock";
    }

    @PostMapping
    public String watch(@RequestParam UUID productId, RedirectAttributes redirect) {
        try {
            client.watchRestock(productId);
            redirect.addFlashAttribute("success", "Watch saved. Watching did not receive stock or charge the wallet.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error",
                    "The watch was not saved. The product must be for sale, pictured, and out of stock.");
        }
        return "redirect:/account/restock";
    }

    @PostMapping("/{productId}/remove")
    public String remove(@PathVariable UUID productId, RedirectAttributes redirect) {
        try {
            client.removeRestockWatch(productId);
            redirect.addFlashAttribute("success", "Watch removed. No stock was received.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error", "The watch was not removed.");
        }
        return "redirect:/account/restock";
    }
}
