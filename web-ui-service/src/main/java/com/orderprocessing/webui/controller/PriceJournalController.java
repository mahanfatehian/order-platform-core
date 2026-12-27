package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.PriceChangeView;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/price-journal")
@PreAuthorize("hasRole('ADMIN')")
public class PriceJournalController {
    private final AuthenticatedPlatformClient client;

    public PriceJournalController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String journal(Model model) {
        List<PriceChangeView> rows = client.priceJournal();
        model.addAttribute("rows", rows == null ? List.of() : rows);
        return "admin/price-journal";
    }
}
