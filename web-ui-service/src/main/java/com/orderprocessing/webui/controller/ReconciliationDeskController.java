package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.ReconciliationReportView;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/reconciliation")
@PreAuthorize("hasRole('ADMIN')")
public class ReconciliationDeskController {
    private final AuthenticatedPlatformClient client;

    public ReconciliationDeskController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String desk(Model model) {
        ReconciliationReportView report = client.reconciliation();
        model.addAttribute("rows", report == null || report.rows() == null ? List.of() : report.rows());
        return "admin/reconciliation/index";
    }

    @PostMapping("/run")
    public String run(RedirectAttributes redirect) {
        int acted = client.runReconciliation();
        redirect.addFlashAttribute("success", "Acted on " + acted + " open holds.");
        return "redirect:/admin/reconciliation";
    }
}
