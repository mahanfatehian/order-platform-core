package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.InventoryView;
import com.orderprocessing.webui.dto.OrderView;
import com.orderprocessing.webui.dto.ProductView;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class OperatorReadinessTest {
    @Test
    void theSummaryCountsGapsAndDoesNotChangeStockOrStatus() {
        InventoryView low = new InventoryView(UUID.randomUUID(), "Bolt", "B", 1, 0, 1, Instant.now());
        ProductView bare = new ProductView(UUID.randomUUID(), "Bare", "d", "S", BigDecimal.ONE, "C", true, 1,
                Instant.now(), Instant.now(), UUID.randomUUID(), null);
        OrderView missing = new OrderView(UUID.randomUUID(), UUID.randomUUID(), "CONFIRMED", BigDecimal.ONE, null,
                List.of(), Instant.now(), Instant.now(), false, null);

        OperatorReadiness readiness = OperatorReadiness.from(List.of(low), List.of(bare), List.of(missing));

        assertThat(readiness.lowStock()).isEqualTo(1);
        assertThat(readiness.missingPictures()).isEqualTo(1);
        assertThat(readiness.addressGaps()).isEqualTo(1);
        assertThat(readiness.confirmed()).isEqualTo(1);
        assertThat(readiness.clear()).isFalse();
    }

    @Test
    void anEmptyShopIsClear() {
        assertThat(OperatorReadiness.from(List.of(), List.of(), List.of()).clear()).isTrue();
    }
}
