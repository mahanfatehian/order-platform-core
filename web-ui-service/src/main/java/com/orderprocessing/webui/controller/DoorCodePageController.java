package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.DoorCodeView;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/delivery/door-codes")
@PreAuthorize("hasRole('DELIVERY')")
public class DoorCodePageController {
    private final AuthenticatedPlatformClient client;

    public DoorCodePageController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<DoorCodeView> codes = client.doorCodes();
        model.addAttribute("codes", codes == null ? List.of() : codes);
        return "admin/delivery/door-codes";
    }
}
