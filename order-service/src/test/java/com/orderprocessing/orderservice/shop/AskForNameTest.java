package com.orderprocessing.orderservice.shop;

import com.orderprocessing.orderservice.model.Order;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AskForNameTest {
    @Test
    void aPersonNameIsKept() {
        assertThat(AskForName.clean("  Reza Karimi  ")).isEqualTo("Reza Karimi");
        assertThat(AskForName.canStore(Order.Status.SHIPPED)).isTrue();
        assertThat(AskForName.canStore(Order.Status.PACKAGED)).isFalse();
    }

    @Test
    void aCardAPriceAndABlankNameAreRefused() {
        assertThatThrownBy(() -> AskForName.clean(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("An ask-for name needs letters");
        assertThatThrownBy(() -> AskForName.clean("shop price"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("An ask-for name is not a price");
        assertThatThrownBy(() -> AskForName.clean("4111111111111111"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("An ask-for name cannot store a card number");
        assertThatThrownBy(() -> AskForName.clean("A"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("An ask-for name is 2 to 40 letters");
    }

    @Test
    void storingTheNameDoesNotDeliverOrCharge() {
        assertThat(AskForName.delivers()).isFalse();
        assertThat(AskForName.charges()).isFalse();
    }
}
