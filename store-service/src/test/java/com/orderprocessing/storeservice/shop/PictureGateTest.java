package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PictureGateTest {
    @Test
    void anActiveProductWithAPictureIsOnTheShelf() {
        assertThat(PictureGate.onShelf(true, UUID.randomUUID())).isTrue();
    }

    @Test
    void aProductWithoutAPictureStaysOffThePublicShelf() {
        assertThat(PictureGate.onShelf(true, null)).isFalse();
        assertThat(PictureGate.onShelf(false, UUID.randomUUID())).isFalse();
    }
}
