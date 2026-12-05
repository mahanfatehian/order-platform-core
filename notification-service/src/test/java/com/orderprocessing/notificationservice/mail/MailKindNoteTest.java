package com.orderprocessing.notificationservice.mail;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MailKindNoteTest {
    @Test
    void theNoteSaysAReadDoesNotRetry() {
        assertThat(MailKindNote.standard().text()).contains("does not retry");
    }

    @Test
    void aBodyNoteIsRejected() {
        assertThatThrownBy(() -> new MailKindNote("the body is shown"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
