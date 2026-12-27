package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.OrderItemView;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class BuyAgainReadyTest {
    @Test
    void aPicturedInStockLineCanReturnToTheCart() {
        UUID id = UUID.randomUUID();
        BuyAgain.Pick pick = BuyAgain.picks(List.of(item(id, 2)),
                List.of(BuyAgain.sample(id, true, UUID.randomUUID(), 5)), 0).get(0);
        assertThat(pick.added()).isTrue();
        assertThat(pick.quantity()).isEqualTo(2);
    }

    private static OrderItemView item(UUID id, int quantity) {
        return new OrderItemView(UUID.randomUUID(), id, "Lamp", BigDecimal.ONE, quantity, BigDecimal.TEN);
    }
}
