package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.PlatformClient;
import com.orderprocessing.webui.config.WebUiProperties;
import com.orderprocessing.webui.shop.MailKindMapper;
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
    private final PlatformClient client;
    private final WebUiProperties properties;

    public MailKindPageController(PlatformClient client, WebUiProperties properties) {
        this.client = client;
        this.properties = properties;
    }

    @GetMapping
    public String desk(Model model) {
        boolean configured = configured();
        model.addAttribute("configured", configured);
        model.addAttribute("desk", configured ? MailKindMapper.toDesk(client.mailKinds()) : MailKindMapper.toDesk(List.of()));
        return "admin/mail/kinds";
    }

    private boolean configured() {
        String url = properties.getServices().getNotificationUrl();
        String key = properties.getServices().getNotificationInternalApiKey();
        return url != null && !url.isBlank() && key != null && !key.isBlank();
    }
}
