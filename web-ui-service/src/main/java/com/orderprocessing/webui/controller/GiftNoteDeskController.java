package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.GiftNoteView;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/gift-notes")
@PreAuthorize("hasRole('ADMIN')")
public class GiftNoteDeskController {
    private final AuthenticatedPlatformClient client;

    public GiftNoteDeskController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<GiftNoteView> notes = client.giftNotes();
        model.addAttribute("notes", notes == null ? List.of() : notes);
        return "admin/gift-notes";
    }
}
