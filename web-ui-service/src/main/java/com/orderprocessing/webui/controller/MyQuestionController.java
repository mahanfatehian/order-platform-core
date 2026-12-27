package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.AuthenticatedPlatformClient;
import com.orderprocessing.webui.dto.ShopQuestionView;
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
@RequestMapping("/account/questions")
@PreAuthorize("isAuthenticated()")
public class MyQuestionController {
    private final AuthenticatedPlatformClient client;

    public MyQuestionController(AuthenticatedPlatformClient client) {
        this.client = client;
    }

    @GetMapping
    public String desk(Model model) {
        List<ShopQuestionView> questions = client.myQuestions();
        model.addAttribute("questions", questions == null ? List.of() : questions);
        model.addAttribute("clientToken", UUID.randomUUID().toString());
        return "orders/questions";
    }

    @PostMapping
    public String ask(@RequestParam(defaultValue = "") String subject,
                      @RequestParam(defaultValue = "") String body,
                      @RequestParam(defaultValue = "") String clientToken,
                      @RequestParam(required = false) String orderId,
                      RedirectAttributes redirect) {
        UUID parsedOrderId = null;
        if (orderId != null && !orderId.isBlank()) {
            try {
                parsedOrderId = UUID.fromString(orderId.trim());
            } catch (IllegalArgumentException exception) {
                redirect.addFlashAttribute("error", "The question was not saved. The order id is not valid.");
                return "redirect:/account/questions";
            }
        }
        String token = clientToken.isBlank() ? UUID.randomUUID().toString() : clientToken;
        try {
            client.askQuestion(subject, body, token, parsedOrderId);
            redirect.addFlashAttribute("success", "Question stored. Asking did not charge the wallet.");
        } catch (BackendClientException exception) {
            redirect.addFlashAttribute("error",
                    "The question was not saved. A question needs a subject of at most 80 characters and a body of at most 1000 characters.");
        }
        return "redirect:/account/questions";
    }
}
