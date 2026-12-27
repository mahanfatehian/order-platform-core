package com.orderprocessing.storeservice.shop;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SavedShelfRuleTest {
    @Test
    void aFoundActivePicturedProductCanBeSaved() {
        assertThat(SavedShelfRule.canSave(true, true, true)).isEmpty();
    }

    @Test
    void aMissingProductIsRefused() {
        assertThat(SavedShelfRule.canSave(false, true, true))
                .containsExactly("That product was not found.");
    }

    @Test
    void aProductNotForSaleIsRefused() {
        assertThat(SavedShelfRule.canSave(true, false, true))
                .containsExactly("A product that is not for sale cannot be saved.");
    }

    @Test
    void aProductWithoutAPictureIsRefused() {
        assertThat(SavedShelfRule.canSave(true, true, false))
                .containsExactly("A product with no picture cannot be saved.");
    }

    @Test
    void bothMissingFlagsAreReportedTogether() {
        assertThat(SavedShelfRule.canSave(true, false, false))
                .containsExactly("A product that is not for sale cannot be saved.",
                        "A product with no picture cannot be saved.");
    }

    @Test
    void aPicturedInStockRowIsACartCandidate() {
        assertThat(SavedShelfRule.canCart(true, true, 1)).isTrue();
        assertThat(SavedShelfRule.canCart(true, true, 8)).isTrue();
    }

    @Test
    void anUnavailableRowIsNotACartCandidate() {
        assertThat(SavedShelfRule.canCart(false, true, 5)).isFalse();
        assertThat(SavedShelfRule.canCart(true, false, 5)).isFalse();
        assertThat(SavedShelfRule.canCart(true, true, 0)).isFalse();
        assertThat(SavedShelfRule.canCart(false, false, 0)).isFalse();
    }

    @Test
    void savingDoesNotAffectTheWallet() {
        assertThat(SavedShelfRule.affectsWallet()).isFalse();
    }

    @Test
    void savingDoesNotChangeStock() {
        assertThat(SavedShelfRule.changesStock()).isFalse();
    }
}
