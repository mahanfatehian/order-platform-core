package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.PickupCodeView;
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
@RequestMapping("/admin/warehouse/pickup-codes")
@PreAuthorize("hasRole('WAREHOUSE')")
public class PickupCodePageController {
    private final AuthenticatedPlatformClient client;

    public PickupCodePageController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<PickupCodeView> codes = client.pickupCodes();
        model.addAttribute("codes", codes == null ? List.of() : codes);
        return "admin/warehouse/pickup-codes";
    }

    @PostMapping
    public String store(@RequestParam UUID orderId, @RequestParam String code, RedirectAttributes redirect) {
        try {
            client.storePickupCode(orderId, code);
            redirect.addFlashAttribute("success", "Pickup code saved. The order was not shipped.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error",
                    "The code was not saved. Use four digits on a packaged order, and do not store a card number.");
        }
        return "redirect:/admin/warehouse/pickup-codes";
    }
}
