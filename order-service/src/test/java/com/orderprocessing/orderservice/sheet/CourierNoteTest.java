package com.orderprocessing.orderservice.sheet;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CourierNoteTest {
    @Test
    void aBlankNoteStaysEmpty() {
        assertThat(CourierNote.clean(null)).isEmpty();
        assertThat(CourierNote.clean("   \n\t ")).isEmpty();
    }

    @Test
    void aNoteIsTidiedWithoutMovingPrices() {
        assertThat(CourierNote.clean("  Leave at desk.\r\nCall\t twice  ")).isEqualTo("Leave at desk. Call twice");
        assertThat(CourierNote.affectsPrice()).isFalse();
    }

    @Test
    void aNoteOverTheLimitIsRefused() {
        String tooLong = "a".repeat(241);
        assertThatThrownBy(() -> CourierNote.clean(tooLong))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A courier note is at most 240 characters");
        assertThat(CourierNote.clean("a".repeat(240))).hasSize(240);
    }

    @Test
    void aCardNumberIsRefusedEvenWhenGrouped() {
        assertThatThrownBy(() -> CourierNote.clean("Pay with 4111 1111 1111 1111 at the door"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A courier note cannot store a card number");
        assertThatThrownBy(() -> CourierNote.clean("4111-1111-1111-1111"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A courier note cannot store a card number");
    }

    @Test
    void aPhoneNumberIsStillAPhoneNumber() {
        assertThat(CourierNote.clean("Call 09123456789")).isEqualTo("Call 09123456789");
    }
}
