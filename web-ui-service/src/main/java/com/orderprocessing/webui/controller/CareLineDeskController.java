package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.CareLineView;
import com.orderprocessing.webui.exception.BackendClientException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequestMapping("/admin/care-lines")
@PreAuthorize("hasRole('ADMIN')")
public class CareLineDeskController {
    private final AuthenticatedPlatformClient client;

    public CareLineDeskController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String desk(@RequestParam(required = false) UUID productId, Model model) {
        CareLineView care = productId == null ? new CareLineView(null, "") : client.careLine(productId);
        model.addAttribute("care", care == null ? new CareLineView(productId, "") : care);
        model.addAttribute("productId", productId);
        return "admin/care-lines";
    }

    @PostMapping
    public String set(@RequestParam UUID productId, @RequestParam(defaultValue = "") String line,
                      RedirectAttributes redirect) {
        try {
            client.setCareLine(productId, line);
            redirect.addFlashAttribute("success", "Care line saved. The price was not changed.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error",
                    "The care line was not saved. It must be at most 200 characters and cannot store a card number.");
        }
        return "redirect:/admin/care-lines?productId=" + productId;
    }
}
