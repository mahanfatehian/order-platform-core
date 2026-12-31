package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.QuietHourView;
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
@RequestMapping("/admin/quiet-hour")
@PreAuthorize("hasRole('ADMIN')")
public class QuietHourDeskController {
    private final AuthenticatedPlatformClient client;

    public QuietHourDeskController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        QuietHourView quiet = client.quietHour();
        model.addAttribute("quiet", quiet == null ? new QuietHourView(null, null) : quiet);
        return "admin/quiet-hour";
    }

    @PostMapping
    public String set(@RequestParam String hour, RedirectAttributes redirect) {
        try {
            client.setQuietHour(hour);
            redirect.addFlashAttribute("success", "Quiet hour saved. No order was shipped.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error", "The hour was not saved. Use 16 to 21, not a price.");
        }
        return "redirect:/admin/quiet-hour";
    }
}
