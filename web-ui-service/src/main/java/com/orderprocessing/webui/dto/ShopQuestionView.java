package com.orderprocessing.webui.dto;

import java.time.Instant;
import java.util.UUID;

public record ShopQuestionView(UUID id, UUID userId, UUID orderId, String subject, String body, String reply,
                               Instant createdAt, Instant repliedAt) {
}
