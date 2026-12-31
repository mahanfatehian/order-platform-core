package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.PickupCodeView;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/account/pickup")
@PreAuthorize("isAuthenticated()")
public class MyPickupCodeController {
    private final AuthenticatedPlatformClient client;

    public MyPickupCodeController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<PickupCodeView> codes = client.myPickupCodes();
        model.addAttribute("codes", codes == null ? List.of() : codes);
        return "orders/pickup";
    }
}
