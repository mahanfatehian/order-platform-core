package com.orderprocessing.orderservice.carrier;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CarrierRejectionNoteTest {
    @Test
    void theNoteSaysThereIsNoPrice() {
        assertThat(CarrierRejectionNote.standard().text()).contains("no price");
    }

    @Test
    void aPriceNoteIsRejected() {
        assertThatThrownBy(() -> new CarrierRejectionNote("the carrier quoted a price"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
