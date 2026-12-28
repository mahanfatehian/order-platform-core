package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.RestockWatchView;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/restock-watches")
@PreAuthorize("hasRole('ADMIN')")
public class RestockDeskController {
    private final AuthenticatedPlatformClient client;

    public RestockDeskController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String desk(Model model) {
        List<RestockWatchView> watches = client.adminRestockWatches();
        model.addAttribute("watches", watches == null ? List.of() : watches);
        return "admin/restock-watches";
    }
}
