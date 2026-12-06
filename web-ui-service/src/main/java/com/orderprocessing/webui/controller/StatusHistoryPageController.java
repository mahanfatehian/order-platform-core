package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.StatusHistoryPageView;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/status-history")
@PreAuthorize("hasRole('ADMIN')")
public class StatusHistoryPageController {
    private final AuthenticatedPlatformClient client;

    public StatusHistoryPageController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String desk(Model model) {
        StatusHistoryPageView page = client.statusHistory();
        model.addAttribute("page", page == null ? StatusHistoryPageView.empty() : page);
        return "admin/orders/history";
    }
}
