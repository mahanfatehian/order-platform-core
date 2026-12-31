package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.BoxSizeView;
import com.orderprocessing.webui.exception.BackendClientException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/admin/warehouse/box-sizes")
@PreAuthorize("hasRole('WAREHOUSE')")
public class BoxSizePageController {
    private final AuthenticatedPlatformClient client;

    public BoxSizePageController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<BoxSizeView> sizes = client.boxSizes();
        model.addAttribute("sizes", sizes == null ? List.of() : sizes);
        return "admin/warehouse/box-sizes";
    }

    @PostMapping
    public String store(@RequestParam UUID orderId, @RequestParam String boxSize, RedirectAttributes redirect) {
        try {
            client.storeBoxSize(orderId, boxSize);
            redirect.addFlashAttribute("success", "Box size saved. The order was not shipped.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error",
                    "The size was not saved. The order must be packaged, and a size is stored once.");
        }
        return "redirect:/admin/warehouse/box-sizes";
    }
}
