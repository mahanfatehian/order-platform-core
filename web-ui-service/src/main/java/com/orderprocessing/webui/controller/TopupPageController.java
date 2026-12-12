package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.TopupChargeView;
import com.orderprocessing.webui.dto.TopupStartView;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

@Controller
public class TopupPageController {
    private final AuthenticatedPlatformClient client;

    public TopupPageController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping("/app/topup")
    public String form(Model model) {
        model.addAttribute("charged", null);
        return "wallet/topup";
    }

    @PostMapping("/app/topup")
    public String start(@RequestParam long amountRials, Model model) {
        TopupStartView start = client.startTopup(amountRials, UUID.randomUUID().toString());
        model.addAttribute("start", start);
        model.addAttribute("charged", null);
        return "wallet/topup";
    }

    @PostMapping("/app/topup/callback")
    public String callback(@RequestParam UUID intentId, @RequestParam String authority, @RequestParam String rawStatus,
                           @RequestParam long reportedAmountRials, Model model) {
        TopupChargeView result = client.completeTopup(intentId, authority, rawStatus, reportedAmountRials);
        model.addAttribute("charged", result.charged());
        model.addAttribute("outcome", result.outcome());
        model.addAttribute("reason", result.reason());
        return "wallet/topup";
    }
}
