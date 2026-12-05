package com.orderprocessing.orderservice.tax;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InvoiceCopyTest {
    @Test
    void aCopyKeepsGoodsTaxAndTheChargedRials() {
        UUID orderId = UUID.randomUUID();
        InvoiceCopy copy = new InvoiceCopy(orderId, 1000L, 1000, 100L, 1100L);

        assertThat(copy.orderId()).isEqualTo(orderId);
        assertThat(copy.goodsMinor()).isEqualTo(1000L);
        assertThat(copy.taxMinor()).isEqualTo(100L);
        assertThat(copy.chargedMinor()).isEqualTo(1100L);
        assertThat(copy.rateBps()).isEqualTo(1000);
    }

    @Test
    void aCopyRejectsAChargedAmountThatDoesNotAddUp() {
        assertThatThrownBy(() -> new InvoiceCopy(UUID.randomUUID(), 1000L, 0, 0L, 999L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("goods and tax");
    }

    @Test
    void aCopyDoesNotMultiplyRialsByOneHundred() {
        InvoiceCopy copy = new InvoiceCopy(UUID.randomUUID(), 29L, 0, 0L, 29L);

        assertThat(copy.chargedMinor()).isEqualTo(29L);
    }
}
