package com.orderprocessing.notificationservice.mail;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/mail-sends/kinds")
public class MailKindController {
    private final MailKindCounts counts;

    public MailKindController(MailKindCounts counts) {
        this.counts = counts;
    }

    @GetMapping
    public List<MailKindCount> kinds() {
        return counts.all();
    }
}
