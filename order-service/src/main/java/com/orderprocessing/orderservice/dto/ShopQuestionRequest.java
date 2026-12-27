package com.orderprocessing.orderservice.dto;

import java.util.UUID;

public record ShopQuestionRequest(String subject, String body, String clientToken, UUID orderId) {
}
