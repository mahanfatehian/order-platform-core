package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.ClosureView;
import com.orderprocessing.webui.exception.BackendClientException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/admin/closures")
@PreAuthorize("hasRole('ADMIN')")
public class ClosureDeskController {
    private final AuthenticatedPlatformClient client;

    public ClosureDeskController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String desk(Model model) {
        List<ClosureView> closures = client.closures();
        model.addAttribute("closures", closures == null ? List.of() : closures);
        return "admin/closures";
    }

    @PostMapping
    public String add(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                      @RequestParam(defaultValue = "") String reason,
                      RedirectAttributes redirect) {
        try {
            client.addClosure(date, reason);
            redirect.addFlashAttribute("success", "Closure saved. An existing order is not rewritten.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error", "The closure was not saved. A closure needs a date and a reason of at most 80 characters.");
        }
        return "redirect:/admin/closures";
    }

    @PostMapping("/{date}/remove")
    public String remove(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                         RedirectAttributes redirect) {
        try {
            client.removeClosure(date);
            redirect.addFlashAttribute("success", "Closure removed.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error", "The closure was not removed.");
        }
        return "redirect:/admin/closures";
    }
}
