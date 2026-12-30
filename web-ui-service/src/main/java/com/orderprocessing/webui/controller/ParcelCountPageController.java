package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.ParcelCountView;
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
@RequestMapping("/admin/warehouse/parcel-counts")
@PreAuthorize("hasRole('WAREHOUSE')")
public class ParcelCountPageController {
    private final AuthenticatedPlatformClient client;

    public ParcelCountPageController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<ParcelCountView> counts = client.parcelCounts();
        model.addAttribute("counts", counts == null ? List.of() : counts);
        return "admin/warehouse/parcel-counts";
    }

    @PostMapping
    public String store(@RequestParam UUID orderId, @RequestParam Integer pieces, RedirectAttributes redirect) {
        try {
            client.storeParcelCount(orderId, pieces);
            redirect.addFlashAttribute("success", "Parcel count saved. The order was not shipped.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error",
                    "The count was not saved. The order must be packaged, and a count is stored once.");
        }
        return "redirect:/admin/warehouse/parcel-counts";
    }
}
