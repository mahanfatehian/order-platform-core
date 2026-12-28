package com.orderprocessing.orderservice.shop;

import com.orderprocessing.orderservice.model.Order;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DeliveryAttemptTest {
    @Test
    void aReasonIsFolded() {
        assertThat(DeliveryAttempt.clean("  No one\r\nhome  ")).isEqualTo("No one home");
    }

    @Test
    void anEmptyReasonIsRefused() {
        assertThatThrownBy(() -> DeliveryAttempt.clean(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A delivery attempt needs a reason");
        assertThatThrownBy(() -> DeliveryAttempt.clean(" \t "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A delivery attempt needs a reason");
    }

    @Test
    void aLongReasonIsRefused() {
        assertThat(DeliveryAttempt.clean("a".repeat(160))).hasSize(160);
        assertThatThrownBy(() -> DeliveryAttempt.clean("a".repeat(161)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A delivery attempt is at most 160 characters");
    }

    @Test
    void aCardNumberIsRefusedAndAPhoneIsKept() {
        assertThatThrownBy(() -> DeliveryAttempt.clean("4111-1111-1111-1111"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A delivery attempt cannot store a card number");
        assertThat(DeliveryAttempt.clean("Left a note, call 09123456789")).isEqualTo("Left a note, call 09123456789");
    }

    @Test
    void onlyAShippedOrderCanTakeAnAttempt() {
        assertThat(DeliveryAttempt.canRecord(Order.Status.SHIPPED)).isTrue();
        assertThat(DeliveryAttempt.canRecord(Order.Status.CONFIRMED)).isFalse();
        assertThat(DeliveryAttempt.canRecord(Order.Status.PACKAGED)).isFalse();
        assertThat(DeliveryAttempt.canRecord(Order.Status.DELIVERED)).isFalse();
        assertThat(DeliveryAttempt.canRecord(Order.Status.CANCELLED)).isFalse();
        assertThat(DeliveryAttempt.canRecord(Order.Status.FAILED)).isFalse();
        assertThat(DeliveryAttempt.canRecord(Order.Status.PENDING)).isFalse();
        assertThat(DeliveryAttempt.canRecord(null)).isFalse();
    }

    @Test
    void threeAttemptsAreTheLimit() {
        assertThat(DeliveryAttempt.roomForAnother(0)).isTrue();
        assertThat(DeliveryAttempt.roomForAnother(2)).isTrue();
        assertThat(DeliveryAttempt.roomForAnother(3)).isFalse();
        assertThat(DeliveryAttempt.roomForAnother(4)).isFalse();
        assertThat(DeliveryAttempt.MAX_ATTEMPTS).isEqualTo(3);
    }

    @Test
    void recordingDoesNotChangeStatusOrCharge() {
        assertThat(DeliveryAttempt.changesStatus()).isFalse();
        assertThat(DeliveryAttempt.affectsWallet()).isFalse();
    }
}
