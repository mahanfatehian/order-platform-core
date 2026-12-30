package com.orderprocessing.orderservice.shop;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShiftNoteTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 30);

    @Test
    void todayAndAPastDayAreKept() {
        assertThat(ShiftNote.cleanDate(TODAY, TODAY)).isEqualTo(TODAY);
        assertThat(ShiftNote.cleanDate(TODAY.minusDays(1), TODAY)).isEqualTo(TODAY.minusDays(1));
    }

    @Test
    void aFutureDateIsRefused() {
        assertThatThrownBy(() -> ShiftNote.cleanDate(null, TODAY))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shift note needs a date");
        assertThatThrownBy(() -> ShiftNote.cleanDate(TODAY.plusDays(1), TODAY))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shift note is for today or a day already worked");
    }

    @Test
    void textIsFoldedAndACardIsRefused() {
        assertThat(ShiftNote.clean("  Left\tthe  cage open  ")).isEqualTo("Left the cage open");
        assertThatThrownBy(() -> ShiftNote.clean("4111-1111-1111-1111"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shift note cannot store a card number");
        assertThat(ShiftNote.clean("Call 09123456789")).isEqualTo("Call 09123456789");
    }

    @Test
    void aLongNoteIsRefused() {
        assertThat(ShiftNote.clean("a".repeat(200))).hasSize(200);
        assertThatThrownBy(() -> ShiftNote.clean("a".repeat(201)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A shift note is at most 200 characters");
    }

    @Test
    void storingDoesNotPackShipOrCharge() {
        assertThat(ShiftNote.packs()).isFalse();
        assertThat(ShiftNote.ships()).isFalse();
        assertThat(ShiftNote.affectsWallet()).isFalse();
    }
}
