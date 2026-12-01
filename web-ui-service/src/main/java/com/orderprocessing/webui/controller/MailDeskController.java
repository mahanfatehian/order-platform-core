package com.orderprocessing.webui.controller;

import com.orderprocessing.webui.client.PlatformClient;
import com.orderprocessing.webui.config.WebUiProperties;
import com.orderprocessing.webui.dto.MailCountsView;
import com.orderprocessing.webui.dto.MailSendView;
import com.orderprocessing.webui.dto.PageResponse;
import com.orderprocessing.webui.dto.PaginationLinks;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/admin/mail")
@PreAuthorize("hasRole('ADMIN')")
public class MailDeskController {
    static final String NOT_CONFIGURED = "The mail desk is not configured.";
    private static final int PAGE_SIZE = 20;

    private final PlatformClient client;
    private final WebUiProperties properties;

    public MailDeskController(PlatformClient client, WebUiProperties properties) {
        this.client = client;
        this.properties = properties;
    }

    @GetMapping
    public String desk(@RequestParam(defaultValue = "0") int page, Model model) {
        if (!configured()) {
            model.addAttribute("configured", false);
            return "admin/mail/index";
        }
        int safePage = Math.max(page, 0);
        PageResponse<MailSendView> sends = client.mailSends(safePage, PAGE_SIZE);
        model.addAttribute("configured", true);
        model.addAttribute("counts", counts());
        model.addAttribute("sends", sends == null ? PageResponse.empty(safePage, PAGE_SIZE) : sends);
        model.addAttribute("mailPagination",
                PaginationLinks.forPage(sends == null ? PageResponse.empty(safePage, PAGE_SIZE) : sends,
                        "/admin/mail", "page", Map.of()));
        return "admin/mail/index";
    }

    private MailCountsView counts() {
        MailCountsView counts = client.mailCounts();
        return counts == null ? new MailCountsView(0, 0) : counts;
    }

    @PostMapping("/retry")
    public String retry(RedirectAttributes redirect) {
        if (!configured()) {
            redirect.addFlashAttribute("warning", NOT_CONFIGURED);
            return "redirect:/admin/mail";
        }
        int sent = client.retryFailedMail();
        redirect.addFlashAttribute("success", "Sent " + sent + ".");
        return "redirect:/admin/mail";
    }

    private boolean configured() {
        String url = properties.getServices().getNotificationUrl();
        String key = properties.getServices().getNotificationInternalApiKey();
        return url != null && !url.isBlank() && key != null && !key.isBlank();
    }
}
