package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.OpenHourView;
import com.orderprocessing.webui.exception.BackendClientException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/open-hour")
@PreAuthorize("hasRole('ADMIN')")
public class OpenHourDeskController {
    private final AuthenticatedPlatformClient client;

    public OpenHourDeskController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        OpenHourView open = client.openHour();
        model.addAttribute("open", open == null ? new OpenHourView(null, null) : open);
        return "admin/open-hour";
    }

    @PostMapping
    public String set(@RequestParam String hour, RedirectAttributes redirect) {
        try {
            client.setOpenHour(hour);
            redirect.addFlashAttribute("success", "Open hour saved. No order was packed.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error", "The hour was not saved. Use 7 to 11, not a price.");
        }
        return "redirect:/admin/open-hour";
    }
}
