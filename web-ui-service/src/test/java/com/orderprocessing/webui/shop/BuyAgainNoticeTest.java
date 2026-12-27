package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class BuyAgainNoticeTest {
    @Test
    void anEmptyPickSaysNothingWasAdded() {
        assertThat(BuyAgainNotice.of(List.of())).contains("Nothing from this order");
        assertThat(BuyAgainNotice.added(List.of())).isFalse();
    }

    @Test
    void anAcceptedLineSaysNothingWasCharged() {
        assertThat(BuyAgainNotice.of(List.of(new BuyAgain.Pick(UUID.randomUUID(), 1, null))))
                .contains("Nothing was charged");
    }
}
