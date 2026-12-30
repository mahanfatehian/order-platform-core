package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.DamageReportView;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/damage-reports")
@PreAuthorize("hasRole('ADMIN')")
public class DamageReportDeskController {
    private final AuthenticatedPlatformClient client;

    public DamageReportDeskController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<DamageReportView> reports = client.damageReports();
        model.addAttribute("reports", reports == null ? List.of() : reports);
        return "admin/damage-reports";
    }
}
