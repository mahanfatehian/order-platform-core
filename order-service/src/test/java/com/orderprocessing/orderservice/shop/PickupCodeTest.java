package com.orderprocessing.orderservice.shop;

import com.orderprocessing.orderservice.model.Order;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PickupCodeTest {
    @Test
    void fourDigitsAreKept() {
        assertThat(PickupCode.clean(" 4821 ")).isEqualTo("4821");
        assertThat(PickupCode.clean("12-34")).isEqualTo("1234");
    }

    @Test
    void aCardAPriceAndAShortCodeAreRefused() {
        assertThatThrownBy(() -> PickupCode.clean(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A pickup code needs four digits");
        assertThatThrownBy(() -> PickupCode.clean("4821 toman"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A pickup code is not a price");
        assertThatThrownBy(() -> PickupCode.clean("4111 1111 1111 1111"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A pickup code cannot store a card number");
        assertThatThrownBy(() -> PickupCode.clean("482"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A pickup code is four digits");
    }

    @Test
    void onlyAPackagedOrderCanTakeACode() {
        assertThat(PickupCode.canStore(Order.Status.PACKAGED)).isTrue();
        assertThat(PickupCode.canStore(Order.Status.CONFIRMED)).isFalse();
        assertThat(PickupCode.canStore(Order.Status.SHIPPED)).isFalse();
        assertThat(PickupCode.canStore(Order.Status.DELIVERED)).isFalse();
        assertThat(PickupCode.canStore(Order.Status.PENDING)).isFalse();
        assertThat(PickupCode.canStore(Order.Status.CANCELLED)).isFalse();
        assertThat(PickupCode.canStore(Order.Status.FAILED)).isFalse();
        assertThat(PickupCode.canStore(null)).isFalse();
    }

    @Test
    void aCodeDoesNotShipOrCharge() {
        assertThat(PickupCode.ships()).isFalse();
        assertThat(PickupCode.affectsWallet()).isFalse();
    }
}
