package com.orderprocessing.webui.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MerchantSaleTest {
    @Test
    void theMerchantPathNamesTheGatewayAndDoesNotClaimALaunch() {
        String joined = String.join(" ", MerchantSale.steps());
        assertThat(joined).contains("iran-sandbox");
        assertThat(joined).contains("verify succeeds");
        assertThat(joined).contains("not a launch");
        assertThat(joined.toLowerCase()).doesNotContain("card");
    }
}
