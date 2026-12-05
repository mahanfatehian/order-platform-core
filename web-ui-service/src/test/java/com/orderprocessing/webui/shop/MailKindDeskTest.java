package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MailKindDeskTest {
    @Test
    void theDeskAddsFailedCountsAndDoesNotKeepABody() {
        MailKindDesk desk = new MailKindDesk(List.of(
                new MailKindLine("CONFIRMED", 2, 1),
                new MailKindLine("SHIPPED", 0, 0),
                new MailKindLine("DELIVERED", 4, 0),
                new MailKindLine("FAILED", 1, 2),
                new MailKindLine("REFUND", 0, 1)));

        assertThat(desk.failed()).isEqualTo(4);
        assertThat(desk.lines()).hasSize(5);
    }

    @Test
    void aDeskWithTheWrongNumberOfKindsIsRejected() {
        assertThatThrownBy(() -> new MailKindDesk(List.of(new MailKindLine("CONFIRMED", 0, 0))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("five");
    }
}
