package com.orderprocessing.webui.shop;

import com.orderprocessing.webui.dto.ReturnView;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CustomerReturnTest {
    @Test
    void aRequestedReturnStaysAReadAndDoesNotClaimARefund() {
        CustomerReturn row = CustomerReturn.from(new ReturnView(
                UUID.randomUUID(), UUID.randomUUID(), "REQUESTED", "DELIVERED", null));

        assertThat(row.requested()).isTrue();
        assertThat(row.orderStatus()).isEqualTo("DELIVERED");
        assertThat(row.sentence()).contains("does not refund").contains("stays delivered");
    }

    @Test
    void anAcceptedReturnNamesTheOneRefundAndKeepsTheOrderDelivered() {
        CustomerReturn row = CustomerReturn.from(new ReturnView(
                UUID.randomUUID(), UUID.randomUUID(), "ACCEPTED", "DELIVERED", UUID.randomUUID()));

        assertThat(row.sentence()).contains("refunded once").contains("stays delivered");
    }

    @Test
    void aRejectedReturnLeavesMoneyWhereItIs() {
        CustomerReturn row = CustomerReturn.from(new ReturnView(
                UUID.randomUUID(), UUID.randomUUID(), "REJECTED", "DELIVERED", null));

        assertThat(row.sentence()).contains("Stock and money stay");
    }

    @Test
    void aMissingReturnIsNotASentence() {
        assertThat(CustomerReturn.from(null)).isNull();
    }
}
