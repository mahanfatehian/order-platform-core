package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.exception.ForbiddenOperationException;
import com.orderprocessing.orderservice.model.Order;
import com.orderprocessing.orderservice.model.ShopQuestion;
import com.orderprocessing.orderservice.repository.OrderRepository;
import com.orderprocessing.orderservice.repository.ShopQuestionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShopQuestionServiceTest {
    @Mock private ShopQuestionRepository questions;
    @Mock private OrderRepository orders;

    private ShopQuestionService service;
    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        service = new ShopQuestionService(questions, orders);
    }

    @Test
    void theSameTokenReturnsTheExistingRowWithoutSaving() {
        ShopQuestion existing = question(UUID.randomUUID(), userId, "Original subject", "Original body",
                "Original reply", Instant.parse("2026-12-26T10:00:00Z"));
        when(questions.findByUserIdAndClientToken(userId, "token-1")).thenReturn(Optional.of(existing));

        ShopQuestion result = service.ask(userId, null, "Changed subject", "Changed body", "  token-1  ");

        assertThat(result).isSameAs(existing);
        assertThat(result.getBody()).isEqualTo("Original body");
        verify(questions, never()).save(any());
    }

    @Test
    void theFirstAskSavesOneCleanedOpenRow() {
        when(questions.findByUserIdAndClientToken(userId, "token-2")).thenReturn(Optional.empty());
        when(questions.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ShopQuestion result = service.ask(userId, null, "  Subject  ", "  Body  ", "  token-2  ");

        ArgumentCaptor<ShopQuestion> saved = ArgumentCaptor.forClass(ShopQuestion.class);
        verify(questions).save(saved.capture());
        assertThat(saved.getValue()).isSameAs(result);
        assertThat(result.getId()).isNotNull();
        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(result.getOrderId()).isNull();
        assertThat(result.getSubject()).isEqualTo("Subject");
        assertThat(result.getBody()).isEqualTo("Body");
        assertThat(result.getReply()).isEmpty();
        assertThat(result.getClientToken()).isEqualTo("token-2");
        assertThat(result.getCreatedAt()).isNotNull();
        assertThat(result.getRepliedAt()).isNull();
    }

    @Test
    void someoneElsesOrderThrowsAndSavesNothing() {
        UUID orderId = UUID.randomUUID();
        Order order = new Order();
        order.setId(orderId);
        order.setUserId(UUID.randomUUID());
        when(orders.findById(orderId)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> service.ask(userId, orderId, "Subject", "Body", "token-3"))
                .isInstanceOf(ForbiddenOperationException.class);

        verify(questions, never()).save(any());
    }

    @Test
    void theFirstReplySavesAndSetsRepliedAt() {
        UUID questionId = UUID.randomUUID();
        ShopQuestion existing = question(questionId, userId, "Subject", "Body", "", null);
        when(questions.findById(questionId)).thenReturn(Optional.of(existing));
        when(questions.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ShopQuestion result = service.reply(questionId, "  We are checking.  ");

        verify(questions).save(existing);
        assertThat(result.getReply()).isEqualTo("We are checking.");
        assertThat(result.getRepliedAt()).isNotNull();
    }

    @Test
    void theSameReplyAgainReturnsTheRowWithoutSaving() {
        UUID questionId = UUID.randomUUID();
        Instant repliedAt = Instant.parse("2026-12-26T11:00:00Z");
        ShopQuestion existing = question(questionId, userId, "Subject", "Body", "We are checking.", repliedAt);
        when(questions.findById(questionId)).thenReturn(Optional.of(existing));

        ShopQuestion result = service.reply(questionId, "  We are checking.  ");

        assertThat(result).isSameAs(existing);
        assertThat(result.getRepliedAt()).isEqualTo(repliedAt);
        verify(questions, never()).save(any());
    }

    @Test
    void aSecondDifferentReplyThrowsAndDoesNotSave() {
        UUID questionId = UUID.randomUUID();
        Instant repliedAt = Instant.parse("2026-12-26T11:00:00Z");
        ShopQuestion existing = question(questionId, userId, "Subject", "Body", "First reply", repliedAt);
        when(questions.findById(questionId)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.reply(questionId, "Second reply"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("A question is replied once");

        assertThat(existing.getReply()).isEqualTo("First reply");
        assertThat(existing.getRepliedAt()).isEqualTo(repliedAt);
        verify(questions, never()).save(any());
    }

    @Test
    void theQueueReadListsOpenOldestFirstThenAnsweredAndDoesNotSave() {
        ShopQuestion answeredOld = question(UUID.randomUUID(), userId, "A1", "Body", "Done", Instant.parse("2026-12-26T09:00:00Z"));
        answeredOld.setCreatedAt(Instant.parse("2026-12-26T08:00:00Z"));
        ShopQuestion openOld = question(UUID.randomUUID(), userId, "A2", "Body", "", null);
        openOld.setCreatedAt(Instant.parse("2026-12-26T09:00:00Z"));
        ShopQuestion openNew = question(UUID.randomUUID(), userId, "A3", "Body", "", null);
        openNew.setCreatedAt(Instant.parse("2026-12-26T10:00:00Z"));
        ShopQuestion answeredNew = question(UUID.randomUUID(), userId, "A4", "Body", "Done", Instant.parse("2026-12-27T09:00:00Z"));
        answeredNew.setCreatedAt(Instant.parse("2026-12-26T11:00:00Z"));
        when(questions.findAllByOrderByCreatedAtAscIdAsc())
                .thenReturn(List.of(answeredOld, openOld, openNew, answeredNew));

        List<ShopQuestion> queue = service.queue();

        assertThat(queue).containsExactly(openOld, openNew, answeredOld, answeredNew);
        verify(questions, never()).save(any());
    }

    @Test
    void mineReturnsCallersRowsWithoutSaving() {
        ShopQuestion row = question(UUID.randomUUID(), userId, "Subject", "Body", "", null);
        when(questions.findByUserIdOrderByCreatedAtDescIdDesc(userId)).thenReturn(List.of(row));

        assertThat(service.mine(userId)).containsExactly(row);
        verify(questions, never()).save(any());
    }

    private ShopQuestion question(UUID id, UUID owner, String subject, String body, String reply, Instant repliedAt) {
        ShopQuestion question = new ShopQuestion();
        question.setId(id);
        question.setUserId(owner);
        question.setSubject(subject);
        question.setBody(body);
        question.setReply(reply);
        question.setRepliedAt(repliedAt);
        question.setClientToken("token");
        question.setCreatedAt(Instant.parse("2026-12-26T10:00:00Z"));
        return question;
    }
}
