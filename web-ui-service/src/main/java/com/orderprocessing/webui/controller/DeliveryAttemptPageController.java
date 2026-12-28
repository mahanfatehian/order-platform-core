package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.DeliveryAttemptView;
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
@RequestMapping("/admin/delivery/attempts")
@PreAuthorize("hasRole('DELIVERY')")
public class DeliveryAttemptPageController {
    private final AuthenticatedPlatformClient client;

    public DeliveryAttemptPageController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<DeliveryAttemptView> attempts = client.deliveryAttempts();
        model.addAttribute("attempts", attempts == null ? List.of() : attempts);
        return "admin/delivery/attempts";
    }

    @PostMapping
    public String record(@RequestParam UUID orderId, @RequestParam String reason, RedirectAttributes redirect) {
        try {
            client.recordDeliveryAttempt(orderId, reason);
            redirect.addFlashAttribute("success", "Attempt recorded. The order status was not changed.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error",
                    "The attempt was not recorded. The order must be shipped, and three attempts are the limit.");
        }
        return "redirect:/admin/delivery/attempts";
    }
}
