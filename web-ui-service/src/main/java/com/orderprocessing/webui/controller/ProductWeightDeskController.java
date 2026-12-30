package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.ProductWeightView;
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
@RequestMapping("/admin/weights")
@PreAuthorize("hasRole('ADMIN')")
public class ProductWeightDeskController {
    private final AuthenticatedPlatformClient client;

    public ProductWeightDeskController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<ProductWeightView> weights = client.productWeights();
        model.addAttribute("weights", weights == null ? List.of() : weights);
        return "admin/weights";
    }

    @PostMapping
    public String set(@RequestParam UUID productId, @RequestParam String grams, RedirectAttributes redirect) {
        try {
            client.setProductWeight(productId, grams);
            redirect.addFlashAttribute("success", "Weight saved. The price and the stock were not changed.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error", "The weight was not saved. Use grams, not a price.");
        }
        return "redirect:/admin/weights";
    }
}
