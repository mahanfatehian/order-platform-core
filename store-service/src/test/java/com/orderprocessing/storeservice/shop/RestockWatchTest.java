package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class RestockWatchTest {
    @Test
    void anOutOfStockPicturedProductCanBeWatched() {
        assertThat(RestockWatch.canWatch(true, true, true, 0)).isEmpty();
    }

    @Test
    void aMissingProductIsRefused() {
        assertThat(RestockWatch.canWatch(false, true, true, 0))
                .containsExactly("That product was not found.");
    }

    @Test
    void aProductNotForSaleIsRefused() {
        assertThat(RestockWatch.canWatch(true, false, true, 0))
                .containsExactly("A product that is not for sale cannot be watched.");
    }

    @Test
    void aProductWithoutAPictureIsRefused() {
        assertThat(RestockWatch.canWatch(true, true, false, 0))
                .containsExactly("A product with no picture cannot be watched.");
    }

    @Test
    void aProductThatCanBeBoughtIsRefused() {
        assertThat(RestockWatch.canWatch(true, true, true, 1))
                .containsExactly("A product that can be bought is not a restock watch.");
        assertThat(RestockWatch.canWatch(true, true, true, 4))
                .containsExactly("A product that can be bought is not a restock watch.");
    }

    @Test
    void severalProblemsAreReportedTogether() {
        assertThat(RestockWatch.canWatch(true, false, false, 2)).containsExactly(
                "A product that is not for sale cannot be watched.",
                "A product with no picture cannot be watched.",
                "A product that can be bought is not a restock watch.");
    }

    @Test
    void watchingDoesNotMoveMoneyOrStock() {
        assertThat(RestockWatch.affectsWallet()).isFalse();
        assertThat(RestockWatch.receivesStock()).isFalse();
    }
}
