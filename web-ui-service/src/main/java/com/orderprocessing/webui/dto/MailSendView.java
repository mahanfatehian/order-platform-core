package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record MailSendView(
        UUID id,
        UUID eventId,
        String kind,
        String status,
        int attempts,
        Instant createdAt,
        Instant sentAt,
        String subject
) {
}
