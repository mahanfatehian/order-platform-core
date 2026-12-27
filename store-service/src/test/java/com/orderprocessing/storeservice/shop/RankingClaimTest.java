package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RankingClaimTest {
    @Test
    void aBlankNoticeIsNotARanking() {
        assertThat(RankingClaim.claimsRanking(null)).isFalse();
        assertThat(RankingClaim.claimsRanking("  ")).isFalse();
    }

    @Test
    void aShopNameCanDescribeTheGoods() {
        assertThat(RankingClaim.claimsRanking("North lamp shop")).isFalse();
    }

    @Test
    void aPublicTitleCannotClaimARanking() {
        assertThat(RankingClaim.claimsRanking("The #1 lamp shop")).isTrue();
        assertThat(RankingClaim.claimsRanking("Best seller this week")).isTrue();
        assertThat(RankingClaim.claimsRanking("Top rated headphones")).isTrue();
    }
}
