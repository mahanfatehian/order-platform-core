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
        when(sends.countByKindAndStatus(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any()))
                .thenReturn(0L);
        when(sends.countByKindAndStatus(MailKind.CONFIRMED, MailStatus.SENT)).thenReturn(2L);
        when(sends.countByKindAndStatus(MailKind.CONFIRMED, MailStatus.FAILED)).thenReturn(1L);

        List<MailKindCount> counts = new MailKindCounts(sends).all();

        assertThat(counts).hasSize(MailKind.values().length);
        assertThat(counts).anyMatch(count -> count.kind() == MailKind.CONFIRMED && count.sent() == 2 && count.failed() == 1);
        assertThat(counts).anyMatch(count -> count.kind() == MailKind.REFUND && count.total() == 0);
    }
}
