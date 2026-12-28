package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.ShelfPlaceView;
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
@RequestMapping("/admin/shelf-places")
@PreAuthorize("hasRole('ADMIN')")
public class ShelfPlaceDeskController {
    private final AuthenticatedPlatformClient client;

    public ShelfPlaceDeskController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String desk(Model model) {
        List<ShelfPlaceView> places = client.shelfPlaces();
        model.addAttribute("places", places == null ? List.of() : places);
        return "admin/shelf-places";
    }

    @PostMapping
    public String set(@RequestParam UUID productId, @RequestParam String code, RedirectAttributes redirect) {
        try {
            client.setShelfPlace(productId, code);
            redirect.addFlashAttribute("success", "Shelf place saved. Quantity was not changed.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error",
                    "The place was not saved. Use letters, digits, and hyphens, and do not name a price.");
        }
        return "redirect:/admin/shelf-places";
    }
}
