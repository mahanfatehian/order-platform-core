package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.ShopQuestionView;
import com.orderprocessing.webui.exception.BackendClientException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/admin/questions")
@PreAuthorize("hasRole('ADMIN')")
public class QuestionDeskController {
    private final AuthenticatedPlatformClient client;

    public QuestionDeskController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String queue(Model model) {
        List<ShopQuestionView> questions = client.adminQuestions();
        model.addAttribute("questions", questions == null ? List.of() : questions);
        return "admin/questions";
    }

    @PostMapping("/{id}/reply")
    public String reply(@PathVariable UUID id, @RequestParam(defaultValue = "") String reply,
                        RedirectAttributes redirect) {
        try {
            client.replyQuestion(id, reply);
            redirect.addFlashAttribute("success", "Reply stored. A reply does not change the order or the wallet.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error", "The reply was not saved. A question is replied once.");
        }
        return "redirect:/admin/questions";
    }
}
