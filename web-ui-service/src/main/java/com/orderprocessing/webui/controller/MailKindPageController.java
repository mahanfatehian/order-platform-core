package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.shop.MailKindDesk;
import com.orderprocessing.webui.shop.MailKindLine;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/mail/kinds")
@PreAuthorize("hasRole('ADMIN')")
public class MailKindPageController {
    @GetMapping
    public String desk(Model model) {
        model.addAttribute("desk", new MailKindDesk(List.of(
                new MailKindLine("CONFIRMED", 0, 0),
                new MailKindLine("SHIPPED", 0, 0),
                new MailKindLine("DELIVERED", 0, 0),
                new MailKindLine("FAILED", 0, 0),
                new MailKindLine("REFUND", 0, 0))));
        return "admin/mail/kinds";
    }
}
