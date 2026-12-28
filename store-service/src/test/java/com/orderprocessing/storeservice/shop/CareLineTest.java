package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CareLineTest {
    @Test
    void blankTextClearsTheLine() {
        assertThat(CareLine.clean(null)).isEmpty();
        assertThat(CareLine.clean("  \n\t ")).isEmpty();
    }

    @Test
    void whitespaceIsFolded() {
        assertThat(CareLine.clean("  Wipe\r\ndry.\tKeep flat.  ")).isEqualTo("Wipe dry. Keep flat.");
    }

    @Test
    void aLongLineIsRefused() {
        assertThat(CareLine.clean("a".repeat(200))).hasSize(200);
        assertThatThrownBy(() -> CareLine.clean("a".repeat(201)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A care line is at most 200 characters");
    }

    @Test
    void aCardNumberIsRefused() {
        assertThatThrownBy(() -> CareLine.clean("Pay 4111 1111 1111 1111"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A care line cannot store a card number");
        assertThatThrownBy(() -> CareLine.clean("4111-1111-1111-1111"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A care line cannot store a card number");
    }

    @Test
    void aPhoneNumberIsKept() {
        assertThat(CareLine.clean("Call 09123456789")).isEqualTo("Call 09123456789");
    }

    @Test
    void aCareLineDoesNotChangeThePrice() {
        assertThat(CareLine.changesPrice()).isFalse();
    }
}
