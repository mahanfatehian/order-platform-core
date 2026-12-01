package com.orderprocessing.notificationservice.mail;

import java.util.List;

public record MailSendPage(
        List<MailSendSummary> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public MailSendPage {
        content = content == null ? List.of() : List.copyOf(content);
    }
}
