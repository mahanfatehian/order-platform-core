package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.PackNoteView;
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
@RequestMapping("/admin/warehouse/pack-notes")
@PreAuthorize("hasRole('WAREHOUSE')")
public class PackNotePageController {
    private final AuthenticatedPlatformClient client;

    public PackNotePageController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<PackNoteView> notes = client.packNotes();
        model.addAttribute("notes", notes == null ? List.of() : notes);
        return "admin/warehouse/pack-notes";
    }

    @PostMapping
    public String store(@RequestParam UUID orderId, @RequestParam String note, RedirectAttributes redirect) {
        try {
            client.storePackNote(orderId, note);
            redirect.addFlashAttribute("success", "Pack note saved. The order was not packed or shipped.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error",
                    "The note was not saved. It can be stored once, only while the order is confirmed or packaged.");
        }
        return "redirect:/admin/warehouse/pack-notes";
    }
}
