package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SupportEmailTest {
    @Test
    void aBlankAddressIsAllowed() {
        assertThat(SupportEmail.clean(null)).isEmpty();
        assertThat(SupportEmail.clean("  ")).isEmpty();
    }

    @Test
    void oneAddressIsKept() {
        assertThat(SupportEmail.clean("shop@example.com")).isEqualTo("shop@example.com");
    }

    @Test
    void aLinkIsNotAnAddress() {
        assertThatThrownBy(() -> SupportEmail.clean("https://evil.example"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
