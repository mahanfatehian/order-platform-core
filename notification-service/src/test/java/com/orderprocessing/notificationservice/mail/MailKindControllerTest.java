package com.orderprocessing.notificationservice.mail;

import com.orderprocessing.notificationservice.model.MailKind;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MailKindControllerTest {
    @Test
    void theReadReturnsKindCountsAndDoesNotRetry() {
        MailKindCounts counts = mock(MailKindCounts.class);
        List<MailKindCount> rows = List.of(new MailKindCount(MailKind.CONFIRMED, 1, 0));
        when(counts.all()).thenReturn(rows);

        assertThat(new MailKindController(counts).kinds()).isSameAs(rows);
        verify(counts).all();
    }
}
