package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.OrderItemView;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class BuyAgainSkipTest {
    @Test
    void aMissingProductIsSkipped() {
        UUID id = UUID.randomUUID();
        assertThat(BuyAgain.picks(List.of(item(id, 1)), List.of(), 0).get(0).skipped()).contains("no longer");
    }

    @Test
    void aProductWithoutAPictureIsSkipped() {
        UUID id = UUID.randomUUID();
        assertThat(BuyAgain.picks(List.of(item(id, 1)), List.of(BuyAgain.sample(id, true, null, 5)), 0)
                .get(0).skipped()).contains("no picture");
    }

    private static OrderItemView item(UUID id, int quantity) {
        return new OrderItemView(UUID.randomUUID(), id, "Lamp", BigDecimal.ONE, quantity, BigDecimal.TEN);
    }
}
