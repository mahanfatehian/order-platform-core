package com.orderprocessing.notificationservice.mail;

import com.orderprocessing.notificationservice.model.MailKind;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MailKindCountTest {
    @Test
    void aKindCountAddsSentAndFailedWithoutReadingABody() {
        MailKindCount count = new MailKindCount(MailKind.CONFIRMED, 3, 1);

        assertThat(count.kind()).isEqualTo(MailKind.CONFIRMED);
        assertThat(count.total()).isEqualTo(4);
    }

    @Test
    void aNegativeKindCountIsRejected() {
        assertThatThrownBy(() -> new MailKindCount(MailKind.SHIPPED, -1, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("negative");
    }

    @Test
    void aMissingKindIsRejected() {
        assertThatThrownBy(() -> new MailKindCount(null, 0, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("kind");
    }
}
