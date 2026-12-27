package com.orderprocessing.gateway.example;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ExampleChargeBookTest {
    @Test
    void aFrozenAmountStaysUntilItIsCharged() {
        ExampleChargeBook book = new ExampleChargeBook();
        UUID intent = UUID.randomUUID();
        book.freeze(intent, new ExampleGateway.Frozen(1500L, "IRR", "ex-1"));
        assertThat(book.open(intent)).isPresent();
        assertThat(book.open(intent).orElseThrow().amountRials()).isEqualTo(1500L);
    }

    @Test
    void aSecondFreezeDoesNotReplaceTheFirstAmount() {
        ExampleChargeBook book = new ExampleChargeBook();
        UUID intent = UUID.randomUUID();
        book.freeze(intent, new ExampleGateway.Frozen(1500L, "IRR", "ex-1"));
        book.freeze(intent, new ExampleGateway.Frozen(9L, "IRR", "ex-2"));
        assertThat(book.open(intent).orElseThrow().amountRials()).isEqualTo(1500L);
    }

    @Test
    void aChargedIntentIsNotOpenAgain() {
        ExampleChargeBook book = new ExampleChargeBook();
        UUID intent = UUID.randomUUID();
        book.freeze(intent, new ExampleGateway.Frozen(1500L, "IRR", "ex-1"));
        book.markCharged(intent, 1500L);
        assertThat(book.open(intent)).isEmpty();
        assertThat(book.alreadyCharged(intent)).isTrue();
        assertThat(book.chargedAmount(intent)).isEqualTo(1500L);
    }
}
