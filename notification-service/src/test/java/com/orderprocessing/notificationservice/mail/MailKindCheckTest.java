package com.orderprocessing.notificationservice.mail;

import com.orderprocessing.notificationservice.model.MailKind;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class MailKindCheckTest {
    @Test
    void everyKindMustBePresent() {
        List<MailKindCount> counts = Arrays.stream(MailKind.values())
                .map(kind -> new MailKindCount(kind, 0, 0))
                .toList();

        assertThat(MailKindCheck.coversEveryKind(counts)).isTrue();
        assertThat(MailKindCheck.coversEveryKind(List.of(new MailKindCount(MailKind.CONFIRMED, 1, 0)))).isFalse();
    }
}
