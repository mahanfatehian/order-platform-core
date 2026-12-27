package com.orderprocessing.orderservice.controller;

import com.orderprocessing.orderservice.dto.ShopQuestionReplyRequest;
import com.orderprocessing.orderservice.dto.ShopQuestionRequest;
import com.orderprocessing.orderservice.dto.ShopQuestionResponse;
import com.orderprocessing.orderservice.service.ShopQuestionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class ShopQuestionController {
    private final ShopQuestionService questions;

    public ShopQuestionController(ShopQuestionService questions) {
        this.questions = questions;
    }

    @PostMapping("/me/questions")
    @PreAuthorize("hasRole('USER')")
    public ShopQuestionResponse ask(@AuthenticationPrincipal Jwt jwt, @RequestBody ShopQuestionRequest request) {
        return ShopQuestionResponse.from(questions.ask(userId(jwt), request.orderId(), request.subject(),
                request.body(), request.clientToken()));
    }

    @GetMapping("/me/questions")
    @PreAuthorize("hasRole('USER')")
    public List<ShopQuestionResponse> mine(@AuthenticationPrincipal Jwt jwt) {
        return questions.mine(userId(jwt)).stream().map(ShopQuestionResponse::from).toList();
    }

    @GetMapping("/admin/questions")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ShopQuestionResponse> queue() {
        return questions.queue().stream().map(ShopQuestionResponse::from).toList();
    }

    @PostMapping("/admin/questions/{id}/reply")
    @PreAuthorize("hasRole('ADMIN')")
    public ShopQuestionResponse reply(@PathVariable UUID id, @RequestBody ShopQuestionReplyRequest request) {
        return ShopQuestionResponse.from(questions.reply(id, request.reply()));
    }

    private static UUID userId(Jwt jwt) {
        return UUID.fromString(jwt.getClaimAsString("userId"));
    }
}
