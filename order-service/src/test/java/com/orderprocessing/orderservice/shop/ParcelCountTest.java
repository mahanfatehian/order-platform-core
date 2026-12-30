package com.orderprocessing.orderservice.shop;

import com.orderprocessing.orderservice.model.Order;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ParcelCountTest {
    @Test
    void oneToFourPiecesAreKept() {
        assertThat(ParcelCount.clean(1)).isEqualTo(1);
        assertThat(ParcelCount.clean(4)).isEqualTo(4);
    }

    @Test
    void aMissingOrOutOfRangeCountIsRefused() {
        assertThatThrownBy(() -> ParcelCount.clean(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A parcel count needs a number of pieces");
        assertThatThrownBy(() -> ParcelCount.clean(0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A parcel count is from 1 to 4 pieces");
        assertThatThrownBy(() -> ParcelCount.clean(5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A parcel count is from 1 to 4 pieces");
    }

    @Test
    void onlyAPackagedOrderCanTakeACount() {
        assertThat(ParcelCount.canStore(Order.Status.PACKAGED)).isTrue();
        assertThat(ParcelCount.canStore(Order.Status.CONFIRMED)).isFalse();
        assertThat(ParcelCount.canStore(Order.Status.SHIPPED)).isFalse();
        assertThat(ParcelCount.canStore(Order.Status.DELIVERED)).isFalse();
        assertThat(ParcelCount.canStore(Order.Status.CANCELLED)).isFalse();
        assertThat(ParcelCount.canStore(Order.Status.FAILED)).isFalse();
        assertThat(ParcelCount.canStore(Order.Status.PENDING)).isFalse();
        assertThat(ParcelCount.canStore(null)).isFalse();
    }

    @Test
    void recordingDoesNotShipOrCharge() {
        assertThat(ParcelCount.ships()).isFalse();
        assertThat(ParcelCount.affectsWallet()).isFalse();
    }
}
