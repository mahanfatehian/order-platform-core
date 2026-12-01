package com.orderprocessing.notificationservice.mail;

import com.orderprocessing.notificationservice.model.MailStatus;
import com.orderprocessing.notificationservice.repository.MailSendRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MailCountsTest {
    @Mock MailSendRepository sends;
    @Mock MailService mailService;

    @Test
    void countsNameSentAndFailedAndDoNotRetry() {
        when(sends.countByStatus(MailStatus.SENT)).thenReturn(4L);
        when(sends.countByStatus(MailStatus.FAILED)).thenReturn(2L);
        MailAdminController controller = new MailAdminController(sends, mailService);

        MailCounts counts = controller.counts();

        assertThat(counts.sent()).isEqualTo(4);
        assertThat(counts.failed()).isEqualTo(2);
        verify(mailService, org.mockito.Mockito.never()).retryFailed();
    }

    @Test
    void aNegativeCountIsRejected() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> new MailCounts(-1, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
