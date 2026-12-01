package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.TaxRateChangeView;
import com.orderprocessing.webui.dto.TaxRateView;
import com.orderprocessing.webui.exception.BackendClientException;
import com.orderprocessing.webui.form.TaxRateForm;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/tax")
@PreAuthorize("hasRole('ADMIN')")
public class TaxDeskController {
    static final String OUT_OF_RANGE = "The rate must be an integer from 0 to 10000 basis points.";
    private final AuthenticatedPlatformClient client;

    public TaxDeskController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String desk(Model model) {
        TaxRateView rate = client.taxRate();
        int rateBps = rate == null ? 0 : rate.rateBps();
        String country = rate == null || rate.country() == null || rate.country().isBlank() ? "IR" : rate.country();
        model.addAttribute("country", country);
        model.addAttribute("rateBps", rateBps);
        List<TaxRateChangeView> history = client.taxRateHistory();
        model.addAttribute("history", history == null ? List.of() : history);
        if (!model.containsAttribute("form")) {
            TaxRateForm form = new TaxRateForm();
            form.setRateBps(rateBps);
            model.addAttribute("form", form);
        }
        return "admin/tax/index";
    }

    @PostMapping
    public String update(@Valid @ModelAttribute("form") TaxRateForm form, BindingResult binding,
                         RedirectAttributes redirect) {
        if (binding.hasErrors() || form == null || !form.accepted()) {
            redirect.addFlashAttribute("error", OUT_OF_RANGE);
            return "redirect:/admin/tax";
        }
        try {
            client.setTaxRate(form.getRateBps());
            redirect.addFlashAttribute("success",
                    "Rate saved. Orders already placed keep the rate they stored.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error", OUT_OF_RANGE);
        }
        return "redirect:/admin/tax";
    }
}
