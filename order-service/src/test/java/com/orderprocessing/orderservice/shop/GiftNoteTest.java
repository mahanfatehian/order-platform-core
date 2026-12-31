package com.orderprocessing.orderservice.shop;

import com.orderprocessing.orderservice.model.Order;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GiftNoteTest {
    @Test
    void aShortNoteIsKept() {
        assertThat(GiftNote.clean("  Happy  day  ")).isEqualTo("Happy day");
    }

    @Test
    void aBlankNoteACardAndALongNoteAreRefused() {
        assertThatThrownBy(() -> GiftNote.clean(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A gift note needs text");
        assertThatThrownBy(() -> GiftNote.clean("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A gift note needs text");
        assertThatThrownBy(() -> GiftNote.clean("card 4111-1111-1111-1111"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A gift note cannot store a card number");
        assertThatThrownBy(() -> GiftNote.clean("x".repeat(161)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A gift note is at most 160 characters");
    }

    @Test
    void onlyAConfirmedOrderCanTakeANote() {
        assertThat(GiftNote.canStore(Order.Status.CONFIRMED)).isTrue();
        assertThat(GiftNote.canStore(Order.Status.PACKAGED)).isFalse();
        assertThat(GiftNote.canStore(Order.Status.SHIPPED)).isFalse();
        assertThat(GiftNote.canStore(Order.Status.DELIVERED)).isFalse();
        assertThat(GiftNote.canStore(Order.Status.PENDING)).isFalse();
        assertThat(GiftNote.canStore(Order.Status.CANCELLED)).isFalse();
        assertThat(GiftNote.canStore(Order.Status.FAILED)).isFalse();
        assertThat(GiftNote.canStore(null)).isFalse();
    }

    @Test
    void aNoteDoesNotChargeOrChangeStatus() {
        assertThat(GiftNote.charges()).isFalse();
        assertThat(GiftNote.changesStatus()).isFalse();
    }
}
