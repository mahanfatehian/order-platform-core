package com.orderprocessing.orderservice.service;

import com.orderprocessing.orderservice.model.Order;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class FulfillmentAccessTest {

    @Test
    void warehouseQueueAsksOnlyForConfirmedAndTheSlipAlsoReadsPackaged() {
        assertThat(FulfillmentAccess.queue(Set.of("ROLE_WAREHOUSE")))
                .containsExactly(Order.Status.CONFIRMED);
        assertThat(FulfillmentAccess.slip(Set.of("ROLE_WAREHOUSE")))
                .containsExactly(Order.Status.CONFIRMED, Order.Status.PACKAGED);
    }

    @Test
    void deliverySheetRulesStayAsTheyAre() {
        assertThat(FulfillmentAccess.queue(Set.of("ROLE_DELIVERY")))
                .containsExactly(Order.Status.PACKAGED, Order.Status.SHIPPED);
        assertThat(FulfillmentAccess.slip(Set.of("ROLE_DELIVERY")))
                .containsExactly(Order.Status.PACKAGED, Order.Status.SHIPPED);
    }

    @Test
    void warehouseSlipDoesNotIncludeShipped() {
        assertThat(FulfillmentAccess.slip(Set.of("ROLE_WAREHOUSE")))
                .doesNotContain(Order.Status.SHIPPED, Order.Status.DELIVERED, Order.Status.PENDING);
    }
}
