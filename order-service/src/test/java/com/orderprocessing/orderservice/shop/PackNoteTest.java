package com.orderprocessing.orderservice.shop;

import com.orderprocessing.orderservice.model.Order;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PackNoteTest {
    @Test
    void textIsFolded() {
        assertThat(PackNote.clean("  Fragile\r\nthis side\tup  ")).isEqualTo("Fragile this side up");
    }

    @Test
    void emptyTextIsRefused() {
        assertThatThrownBy(() -> PackNote.clean(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A pack note needs text");
        assertThatThrownBy(() -> PackNote.clean("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A pack note needs text");
    }

    @Test
    void aLongNoteIsRefused() {
        assertThat(PackNote.clean("a".repeat(240))).hasSize(240);
        assertThatThrownBy(() -> PackNote.clean("a".repeat(241)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A pack note is at most 240 characters");
    }

    @Test
    void aCardNumberIsRefusedAndAPhoneIsKept() {
        assertThatThrownBy(() -> PackNote.clean("4111 1111 1111 1111"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A pack note cannot store a card number");
        assertThat(PackNote.clean("Call 09123456789")).isEqualTo("Call 09123456789");
    }

    @Test
    void onlyConfirmedAndPackagedOrdersCanStoreANote() {
        assertThat(PackNote.canStore(Order.Status.CONFIRMED)).isTrue();
        assertThat(PackNote.canStore(Order.Status.PACKAGED)).isTrue();
        assertThat(PackNote.canStore(Order.Status.PENDING)).isFalse();
        assertThat(PackNote.canStore(Order.Status.SHIPPED)).isFalse();
        assertThat(PackNote.canStore(Order.Status.DELIVERED)).isFalse();
        assertThat(PackNote.canStore(Order.Status.CANCELLED)).isFalse();
        assertThat(PackNote.canStore(Order.Status.FAILED)).isFalse();
        assertThat(PackNote.canStore(null)).isFalse();
    }

    @Test
    void storingANoteDoesNotPackShipOrCharge() {
        assertThat(PackNote.packs()).isFalse();
        assertThat(PackNote.ships()).isFalse();
        assertThat(PackNote.affectsWallet()).isFalse();
    }
}
