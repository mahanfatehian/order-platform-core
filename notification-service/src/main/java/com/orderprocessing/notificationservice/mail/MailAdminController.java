package com.orderprocessing.notificationservice.mail;

import com.orderprocessing.notificationservice.model.MailSend;
import com.orderprocessing.notificationservice.repository.MailSendRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/mail-sends")
public class MailAdminController {
    private static final int DEFAULT_SIZE = 20;
    private static final int MAX_SIZE = 100;

    private final MailSendRepository sends;
    private final MailService mailService;

    public MailAdminController(MailSendRepository sends, MailService mailService) {
        this.sends = sends;
        this.mailService = mailService;
    }

    @GetMapping
    public MailSendPage list(@RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "20") int size) {
        int safePage = Math.max(page, 0);
        int safeSize = size < 1 ? DEFAULT_SIZE : Math.min(size, MAX_SIZE);
        Page<MailSend> found = sends.findAll(PageRequest.of(safePage, safeSize, newestFirst()));
        List<MailSendSummary> content = found.getContent().stream().map(MailSendSummary::from).toList();
        return new MailSendPage(content, found.getNumber(), found.getSize(), found.getTotalElements(),
                found.getTotalPages(), found.isFirst(), found.isLast());
    }

    @GetMapping("/counts")
    public MailCounts counts() {
        return new MailCounts(sends.countByStatus(com.orderprocessing.notificationservice.model.MailStatus.SENT),
                sends.countByStatus(com.orderprocessing.notificationservice.model.MailStatus.FAILED));
    }

    @PostMapping("/retry")
    public MailRetryResponse retry() {
        return new MailRetryResponse(mailService.retryFailed());
    }

    static Sort newestFirst() {
        return Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id"));
    }
}
