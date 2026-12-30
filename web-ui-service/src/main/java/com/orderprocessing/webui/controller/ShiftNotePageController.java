package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.ShiftNoteView;
import com.orderprocessing.webui.exception.BackendClientException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/admin/warehouse/shift-notes")
@PreAuthorize("hasRole('WAREHOUSE')")
public class ShiftNotePageController {
    private final AuthenticatedPlatformClient client;

    public ShiftNotePageController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String page(Model model) {
        List<ShiftNoteView> notes = client.shiftNotes();
        model.addAttribute("notes", notes == null ? List.of() : notes);
        return "admin/warehouse/shift-notes";
    }

    @PostMapping
    public String store(@RequestParam LocalDate date, @RequestParam String note, RedirectAttributes redirect) {
        try {
            client.storeShiftNote(date, note);
            redirect.addFlashAttribute("success", "Shift note saved. No order was packed or shipped.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error",
                    "The note was not saved. Use a worked day, store it once, and do not include a card number.");
        }
        return "redirect:/admin/warehouse/shift-notes";
    }
}
