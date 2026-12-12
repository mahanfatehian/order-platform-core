package com.orderprocessing.webui.money;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CheckoutShortfallTest {
    @Test
    void theShortfallIsTheChargedRialsTheWalletDoesNotHave() {
        assertThat(CheckoutShortfall.rials(2500, 1000L)).isEqualTo(1500);
        assertThat(CheckoutShortfall.rials(2500, null)).isEqualTo(2500);
        assertThat(CheckoutShortfall.rials(2500, 2500L)).isZero();
        assertThat(CheckoutShortfall.rials(2500, 3000L)).isZero();
    }
}
