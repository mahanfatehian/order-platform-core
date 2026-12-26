package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.OrderItemView;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class BuyAgainCapTest {
    @Test
    void theCapLimitsHowManyReturnToTheCart() {
        UUID id = UUID.randomUUID();
        assertThat(BuyAgain.picks(List.of(item(id, 8)),
                List.of(BuyAgain.sample(id, true, UUID.randomUUID(), 8)), 3).get(0).quantity()).isEqualTo(3);
    }

    private static OrderItemView item(UUID id, int quantity) {
        return new OrderItemView(UUID.randomUUID(), id, "Lamp", BigDecimal.ONE, quantity, BigDecimal.TEN);
    }
}
