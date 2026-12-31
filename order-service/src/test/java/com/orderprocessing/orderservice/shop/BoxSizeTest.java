package com.orderprocessing.orderservice.shop;

import com.orderprocessing.orderservice.model.Order;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BoxSizeTest {
    @Test
    void smallMediumAndLargeAreKept() {
        assertThat(BoxSize.clean(" small ")).isEqualTo(BoxSize.SMALL);
        assertThat(BoxSize.clean("medium")).isEqualTo(BoxSize.MEDIUM);
        assertThat(BoxSize.clean("LARGE")).isEqualTo(BoxSize.LARGE);
    }

    @Test
    void aPriceWordAndAnUnknownNameAreRefused() {
        assertThatThrownBy(() -> BoxSize.clean(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A box size needs a name");
        assertThatThrownBy(() -> BoxSize.clean("  "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A box size needs a name");
        assertThatThrownBy(() -> BoxSize.clean("large toman"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A box size is not a price");
        assertThatThrownBy(() -> BoxSize.clean("crate"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A box size is small, medium, or large");
    }

    @Test
    void onlyAPackagedOrderCanTakeASize() {
        assertThat(BoxSize.canStore(Order.Status.PACKAGED)).isTrue();
        assertThat(BoxSize.canStore(Order.Status.CONFIRMED)).isFalse();
        assertThat(BoxSize.canStore(Order.Status.SHIPPED)).isFalse();
        assertThat(BoxSize.canStore(Order.Status.DELIVERED)).isFalse();
        assertThat(BoxSize.canStore(Order.Status.CANCELLED)).isFalse();
        assertThat(BoxSize.canStore(Order.Status.FAILED)).isFalse();
        assertThat(BoxSize.canStore(Order.Status.PENDING)).isFalse();
        assertThat(BoxSize.canStore(null)).isFalse();
    }

    @Test
    void recordingDoesNotShipOrCharge() {
        assertThat(BoxSize.ships()).isFalse();
        assertThat(BoxSize.affectsWallet()).isFalse();
    }
}
