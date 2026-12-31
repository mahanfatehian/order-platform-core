package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.GiftNoteView;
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
@RequestMapping("/account/gifts")
@PreAuthorize("isAuthenticated()")
public class MyGiftNoteController {
    private final AuthenticatedPlatformClient client;

    public MyGiftNoteController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<GiftNoteView> notes = client.myGiftNotes();
        model.addAttribute("notes", notes == null ? List.of() : notes);
        return "orders/gifts";
    }

    @PostMapping
    public String store(@RequestParam UUID orderId, @RequestParam String note, RedirectAttributes redirect) {
        try {
            client.storeGiftNote(orderId, note);
            redirect.addFlashAttribute("success", "Gift note saved. The order was not charged.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error",
                    "The note was not saved. It can be stored once, while the order is confirmed, and it cannot hold a card number.");
        }
        return "redirect:/account/gifts";
    }
}
