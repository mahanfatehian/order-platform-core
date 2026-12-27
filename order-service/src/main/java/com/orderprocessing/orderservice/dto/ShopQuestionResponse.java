package com.orderprocessing.orderservice.dto;

import com.orderprocessing.orderservice.model.ShopQuestion;

import java.time.Instant;
import java.util.UUID;

public record ShopQuestionResponse(UUID id, UUID userId, UUID orderId, String subject, String body, String reply,
                                   Instant createdAt, Instant repliedAt) {
    public static ShopQuestionResponse from(ShopQuestion question) {
        return new ShopQuestionResponse(question.getId(), question.getUserId(), question.getOrderId(),
                question.getSubject(), question.getBody(), question.getReply(), question.getCreatedAt(),
                question.getRepliedAt());
    }
}
