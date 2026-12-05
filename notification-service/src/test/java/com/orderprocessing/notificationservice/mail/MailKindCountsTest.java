package com.orderprocessing.notificationservice.mail;

import com.orderprocessing.notificationservice.model.MailKind;
import com.orderprocessing.notificationservice.model.MailStatus;
import com.orderprocessing.notificationservice.repository.MailSendRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MailKindCountsTest {
    @Mock MailSendRepository sends;

    @Test
    void everyKindIsCountedAndAMissingKindIsZero() {
        when(sends.countByKindAndStatus(MailKind.CONFIRMED, MailStatus.SENT)).thenReturn(2L);
        when(sends.countByKindAndStatus(MailKind.CONFIRMED, MailStatus.FAILED)).thenReturn(1L);

        List<MailKindCount> counts = new MailKindCounts(sends).all();

        assertThat(counts).extracting(MailKindCount::kind).containsExactly(MailKind.values());
        MailKindCount confirmed = counts.stream()
                .filter(count -> count.kind() == MailKind.CONFIRMED)
                .findFirst()
                .orElseThrow();
        assertThat(confirmed.sent()).isEqualTo(2);
        assertThat(confirmed.failed()).isEqualTo(1);
        assertThat(counts).filteredOn(count -> count.kind() != MailKind.CONFIRMED)
                .allMatch(count -> count.total() == 0);
    }
}
