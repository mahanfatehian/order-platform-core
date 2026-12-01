package com.orderprocessing.notificationservice.mail;

import com.orderprocessing.notificationservice.model.MailKind;
import com.orderprocessing.notificationservice.model.MailSend;
import com.orderprocessing.notificationservice.model.MailStatus;

import java.time.Instant;
import java.util.UUID;

public record MailSendSummary(
        UUID id,
        UUID eventId,
        MailKind kind,
        MailStatus status,
        int attempts,
        Instant createdAt,
        Instant sentAt,
        String subject
) {
    public static MailSendSummary from(MailSend row) {
        return new MailSendSummary(
                row.getId(),
                row.getEventId(),
                row.getKind(),
                row.getStatus(),
                row.getAttempts(),
                row.getCreatedAt(),
                row.getSentAt(),
                row.getSubject());
    }
}
