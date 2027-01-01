package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.AskForNameView;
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
@RequestMapping("/admin/delivery/ask-for")
@PreAuthorize("hasRole('DELIVERY')")
public class AskForNamePageController {
    private final AuthenticatedPlatformClient client;

    public AskForNamePageController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<AskForNameView> names = client.askForNames();
        model.addAttribute("names", names == null ? List.of() : names);
        return "admin/delivery/ask-for";
    }

    @PostMapping
    public String store(@RequestParam UUID orderId, @RequestParam String name, RedirectAttributes redirect) {
        try {
            client.storeAskForName(orderId, name);
            redirect.addFlashAttribute("success", "Name saved. The order was not delivered.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error",
                    "The name was not saved. The order must be shipped, the name is stored once, and it cannot hold a card number.");
        }
        return "redirect:/admin/delivery/ask-for";
    }
}
