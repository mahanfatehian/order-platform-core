package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.exception.ForbiddenOperationException;
import com.orderprocessing.orderservice.exception.ResourceNotFoundException;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.model.ShopQuestion;
import com.orderprocessing.orderservice.repository.OrderRepository;
import com.orderprocessing.orderservice.repository.ShopQuestionRepository;
import com.orderprocessing.orderservice.shop.ShopQuestionText;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ShopQuestionService {
    private final ShopQuestionRepository questions;
    private final OrderRepository orders;

    public ShopQuestionService(ShopQuestionRepository questions, OrderRepository orders) {
        this.questions = questions;
        this.orders = orders;
    }

    @Transactional
    public ShopQuestion ask(UUID userId, UUID orderId, String subject, String body, String clientToken) {
        String cleanSubject = ShopQuestionText.subject(subject);
        String cleanBody = ShopQuestionText.body(body);
        String cleanToken = ShopQuestionText.token(clientToken);
        if (orderId != null) {
            Order order = orders.findById(orderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
            if (!userId.equals(order.getUserId())) {
                throw new ForbiddenOperationException("This order belongs to another user");
            }
        }
        ShopQuestion existing = questions.findByUserIdAndClientToken(userId, cleanToken).orElse(null);
        if (existing != null) {
            return existing;
        }
        ShopQuestion question = new ShopQuestion();
        question.setId(UUID.randomUUID());
        question.setUserId(userId);
        question.setOrderId(orderId);
        question.setSubject(cleanSubject);
        question.setBody(cleanBody);
        question.setReply("");
        question.setClientToken(cleanToken);
        question.setCreatedAt(Instant.now());
        question.setRepliedAt(null);
        return questions.save(question);
    }

    @Transactional
    public ShopQuestion reply(UUID questionId, String text) {
        String cleanReply = ShopQuestionText.reply(text);
        ShopQuestion question = questions.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
        if (question.getReply() != null && !question.getReply().isBlank()) {
            if (question.getReply().equals(cleanReply)) {
                return question;
            }
            throw new IllegalStateException("A question is replied once");
        }
        question.setReply(cleanReply);
        question.setRepliedAt(Instant.now());
        return questions.save(question);
    }

    @Transactional(readOnly = true)
    public List<ShopQuestion> mine(UUID userId) {
        return questions.findByUserIdOrderByCreatedAtDescIdDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<ShopQuestion> queue() {
        List<ShopQuestion> all = questions.findAllByOrderByCreatedAtAscIdAsc();
        List<ShopQuestion> open = new ArrayList<>();
        List<ShopQuestion> answered = new ArrayList<>();
        for (ShopQuestion question : all) {
            if (question.getReply() == null || question.getReply().isBlank()) {
                open.add(question);
            } else {
                answered.add(question);
            }
        }
        open.addAll(answered);
        return open;
    }
}
