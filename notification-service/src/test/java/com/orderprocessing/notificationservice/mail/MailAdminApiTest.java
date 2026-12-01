package com.orderprocessing.notificationservice.mail;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.orderprocessing.notificationservice.model.MailKind;
import com.orderprocessing.notificationservice.model.MailSend;
import com.orderprocessing.notificationservice.model.MailStatus;
import com.orderprocessing.notificationservice.repository.MailSendRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.lang.reflect.RecordComponent;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MailAdminApiTest {
    private static final String KEY = "test-only-notification-internal-key-0123456789";
    private static final ObjectMapper JSON = new ObjectMapper().findAndRegisterModules();

    @Test
    void theListDtoHasNoBodyAndNoRecipient() throws Exception {
        assertThat(MailSendSummary.class.getRecordComponents())
                .extracting(RecordComponent::getName)
                .containsExactly("id", "eventId", "kind", "status", "attempts", "createdAt", "sentAt", "subject")
                .doesNotContain("body", "recipient");

        MailSend row = stored("hidden@example.com", "Order confirmed", "secret body that must not leave the desk");
        String json = JSON.writeValueAsString(MailSendSummary.from(row));
        JsonNode node = JSON.readTree(json);

        assertThat(node.fieldNames()).toIterable()
                .contains("id", "eventId", "kind", "status", "attempts", "createdAt", "sentAt", "subject")
                .doesNotContain("body", "recipient");
        assertThat(json).doesNotContain("hidden@example.com").doesNotContain("secret body");
        assertThat(node.get("subject").asText()).isEqualTo("Order confirmed");
    }

    @Test
    void aWrongKeyIsRejectedAndListsNothing() throws Exception {
        MailSendRepository repository = mock(MailSendRepository.class);
        MailService mailService = mock(MailService.class);
        MockMvc mvc = desk(repository, mailService, KEY);
        MailSend row = stored("hidden@example.com", "Order shipped", "do not list this");
        when(repository.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(row)));

        String body = mvc.perform(get("/api/admin/mail-sends").header("X-Internal-Api-Key", "wrong-key"))
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();

        assertThat(body).doesNotContain("Order shipped").doesNotContain("hidden@example.com").doesNotContain("do not list");
        verifyNoInteractions(repository, mailService);
    }

    @Test
    void aMissingKeyIsRejected() throws Exception {
        MailSendRepository repository = mock(MailSendRepository.class);
        MailService mailService = mock(MailService.class);
        MockMvc mvc = desk(repository, mailService, KEY);

        mvc.perform(get("/api/admin/mail-sends")).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/admin/mail-sends/retry")).andExpect(status().isUnauthorized());

        verifyNoInteractions(repository, mailService);
    }

    @Test
    void aBlankConfiguredKeyRejectsEveryCall() throws Exception {
        MailSendRepository repository = mock(MailSendRepository.class);
        MailService mailService = mock(MailService.class);
        MockMvc mvc = desk(repository, mailService, "   ");

        mvc.perform(get("/api/admin/mail-sends").header("X-Internal-Api-Key", "   "))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/mail-sends").header("X-Internal-Api-Key", KEY))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(repository, mailService);
        assertThat(InternalApiKey.matches("", "")).isFalse();
        assertThat(InternalApiKey.matches(null, KEY)).isFalse();
        assertThat(InternalApiKey.matches(KEY, KEY)).isTrue();
        assertThat(InternalApiKey.matches(KEY, "other-key")).isFalse();
    }

    @Test
    void aMatchingKeyListsNewestFirstWithoutBodyOrRecipient() throws Exception {
        MailSendRepository repository = mock(MailSendRepository.class);
        MailService mailService = mock(MailService.class);
        MockMvc mvc = desk(repository, mailService, KEY);
        MailSend older = stored("older@example.com", "Older subject", "older body");
        older.setCreatedAt(Instant.parse("2026-11-01T10:00:00Z"));
        MailSend newer = stored("newer@example.com", "Newer subject", "newer body");
        newer.setCreatedAt(Instant.parse("2026-11-02T10:00:00Z"));
        when(repository.findAll(any(Pageable.class))).thenAnswer(invocation -> {
            Pageable pageable = invocation.getArgument(0);
            Sort.Order created = pageable.getSort().getOrderFor("createdAt");
            Sort.Order id = pageable.getSort().getOrderFor("id");
            assertThat(created).isNotNull();
            assertThat(created.isDescending()).isTrue();
            assertThat(id).isNotNull();
            assertThat(id.isDescending()).isTrue();
            return new PageImpl<>(List.of(newer, older), pageable, 2);
        });

        String body = mvc.perform(get("/api/admin/mail-sends").param("page", "0").param("size", "20")
                        .header("X-Internal-Api-Key", KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].subject").value("Newer subject"))
                .andExpect(jsonPath("$.content[0].eventId").value(newer.getEventId().toString()))
                .andExpect(jsonPath("$.content[1].subject").value("Older subject"))
                .andReturn().getResponse().getContentAsString();

        assertThat(body).doesNotContain("older@example.com").doesNotContain("newer@example.com")
                .doesNotContain("older body").doesNotContain("newer body")
                .doesNotContain("\"body\"").doesNotContain("\"recipient\"");
        verify(mailService, never()).retryFailed();
        verify(mailService, never()).send(any(), any(), any(), any(), any());
    }

    @Test
    void retryCallsRetryFailedAndReturnsTheCount() throws Exception {
        MailSendRepository repository = mock(MailSendRepository.class);
        MailService mailService = mock(MailService.class);
        when(mailService.retryFailed()).thenReturn(2);
        MockMvc mvc = desk(repository, mailService, KEY);

        mvc.perform(post("/api/admin/mail-sends/retry").header("X-Internal-Api-Key", KEY)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sent").value(2));

        verify(mailService).retryFailed();
        verify(mailService, never()).send(any(), any(), any(), any(), any());
        verify(mailService, never()).fail(any(), any(), any(), any(), any());
        verifyNoInteractions(repository);
    }

    @Test
    void aReplayedEventIdIsStillOneRow() {
        InMemoryMailSendStore store = new InMemoryMailSendStore();
        MailService service = new MailService(store, new CaptureMailSink());
        UUID eventId = UUID.randomUUID();

        MailSend first = service.send(eventId, MailKind.CONFIRMED, "customer@example.com", "Order confirmed", "same body");
        MailSend replay = service.send(eventId, MailKind.CONFIRMED, "customer@example.com", "Order confirmed", "same body");

        assertThat(store.all()).hasSize(1);
        assertThat(replay.getId()).isEqualTo(first.getId());
        MailSendSummary summary = MailSendSummary.from(store.all().get(0));
        assertThat(summary.eventId()).isEqualTo(eventId);
        assertThat(summary.subject()).isEqualTo("Order confirmed");
        assertThat(MailSendSummary.class.getRecordComponents())
                .extracting(RecordComponent::getName)
                .doesNotContain("body", "recipient");
    }

    private static MockMvc desk(MailSendRepository repository, MailService mailService, String key) {
        return MockMvcBuilders.standaloneSetup(new MailAdminController(repository, mailService))
                .addFilters(new MailAdminKeyFilter(key))
                .build();
    }

    private static MailSend stored(String recipient, String subject, String body) {
        MailSend row = new MailSend();
        row.setId(UUID.randomUUID());
        row.setEventId(UUID.randomUUID());
        row.setKind(MailKind.SHIPPED);
        row.setRecipient(recipient);
        row.setSubject(subject);
        row.setBody(body);
        row.setStatus(MailStatus.FAILED);
        row.setAttempts(1);
        row.setCreatedAt(Instant.parse("2026-11-01T10:00:00Z"));
        return row;
    }

    private static final class InMemoryMailSendStore implements MailSendStore {
        private final List<MailSend> rows = new ArrayList<>();

        @Override
        public Optional<MailSend> findByEventId(UUID eventId) {
            return rows.stream().filter(row -> row.getEventId().equals(eventId)).findFirst();
        }

        @Override
        public MailSend save(MailSend row) {
            rows.removeIf(existing -> existing.getId().equals(row.getId()));
            rows.add(row);
            return row;
        }

        @Override
        public List<MailSend> findByStatus(MailStatus status) {
            return rows.stream().filter(row -> row.getStatus() == status).toList();
        }

        List<MailSend> all() {
            return List.copyOf(rows);
        }
    }
}
