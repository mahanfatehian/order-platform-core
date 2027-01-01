package com.orderprocessing.orderservice.shop;

import com.orderprocessing.orderservice.model.Order;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DoorCodeTest {
    @Test
    void aBuildingCodeIsKept() {
        assertThat(DoorCode.clean(" b-12 ")).isEqualTo("B12");
        assertThat(DoorCode.clean("gate4")).isEqualTo("GATE4");
        assertThat(DoorCode.canStore(Order.Status.CONFIRMED)).isTrue();
        assertThat(DoorCode.canStore(Order.Status.PACKAGED)).isFalse();
    }

    @Test
    void aCardAPriceAndALongMarkAreRefused() {
        assertThatThrownBy(() -> DoorCode.clean(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A door code needs letters or digits");
        assertThatThrownBy(() -> DoorCode.clean("12 toman"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A door code is not a price");
        assertThatThrownBy(() -> DoorCode.clean("4111111111111111"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A door code cannot store a card number");
        assertThatThrownBy(() -> DoorCode.clean("A"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A door code is 2 to 8 letters or digits");
    }

    @Test
    void storingTheCodeDoesNotShipOrCharge() {
        assertThat(DoorCode.ships()).isFalse();
        assertThat(DoorCode.affectsWallet()).isFalse();
    }
}
