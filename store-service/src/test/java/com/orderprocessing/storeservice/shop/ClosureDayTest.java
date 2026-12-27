package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClosureDayTest {
    @Test
    void aReasonIsCleanedAndNotAPrice() {
        assertThat(ClosureDay.cleanReason("  Public   holiday \n ")).isEqualTo("Public holiday");
        assertThat(ClosureDay.affectsPrice()).isFalse();
    }

    @Test
    void aReasonIsRequiredAndBounded() {
        assertThatThrownBy(() -> ClosureDay.cleanReason("   "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A closure needs a reason");
        assertThatThrownBy(() -> ClosureDay.cleanReason(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A closure needs a reason");
        assertThatThrownBy(() -> ClosureDay.cleanReason("a".repeat(81)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A closure reason is at most 80 characters");
        assertThat(ClosureDay.cleanReason("a".repeat(80))).hasSize(80);
    }

    @Test
    void aDateIsRequired() {
        assertThat(ClosureDay.requireDate(LocalDate.parse("2026-12-18"))).isEqualTo(LocalDate.parse("2026-12-18"));
        assertThatThrownBy(() -> ClosureDay.requireDate(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A closure needs a date");
    }
}
