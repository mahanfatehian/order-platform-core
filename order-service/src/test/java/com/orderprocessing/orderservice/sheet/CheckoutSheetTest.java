package com.orderprocessing.orderservice.sheet;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CheckoutSheetTest {
    @Test
    void aReadyCartPricesGoodsTaxAndChargedInRials() {
        CheckoutSheet.Result sheet = CheckoutSheet.price(List.of(lamp(2)), 1000, 50_000L, true, 0, 0, 0);
        assertThat(sheet.mayPlace()).isTrue();
        assertThat(sheet.goodsRials()).isEqualTo(20_000L);
        assertThat(sheet.taxRials()).isEqualTo(2_000L);
        assertThat(sheet.chargedRials()).isEqualTo(22_000L);
        assertThat(sheet.shortfallRials()).isZero();
        assertThat(CheckoutSheet.text(sheet)).contains("22,000 rials").contains("Nothing has been charged yet");
    }

    @Test
    void anEmptyCartCannotBePlaced() {
        CheckoutSheet.Result sheet = CheckoutSheet.price(List.of(), 0, 10_000L, true, 0, 0, 0);
        assertThat(sheet.mayPlace()).isFalse();
        assertThat(sheet.problems()).anyMatch(problem -> problem.contains("empty"));
        assertThat(CheckoutSheet.text(sheet)).contains("Nothing was charged");
    }

    @Test
    void aMissingPictureBlocksTheSheet() {
        CheckoutSheet.LineIn bare = new CheckoutSheet.LineIn(UUID.randomUUID(), "Lamp", 10_000L, 1, 5, true, false);
        CheckoutSheet.Result sheet = CheckoutSheet.price(List.of(bare), 0, 10_000L, true, 0, 0, 0);
        assertThat(sheet.mayPlace()).isFalse();
        assertThat(sheet.lines().get(0).problems()).anyMatch(problem -> problem.contains("no picture"));
        assertThat(sheet.lines().get(0).lineRials()).isZero();
    }

    @Test
    void anInactiveProductBlocksTheSheet() {
        CheckoutSheet.LineIn hidden = new CheckoutSheet.LineIn(UUID.randomUUID(), "Lamp", 10_000L, 1, 5, false, true);
        assertThat(CheckoutSheet.price(List.of(hidden), 0, 10_000L, true, 0, 0, 0).mayPlace()).isFalse();
    }

    @Test
    void aLineOverTheCapIsNotCharged() {
        CheckoutSheet.Result sheet = CheckoutSheet.price(List.of(lamp(6)), 0, 100_000L, true, 0, 5, 0);
        assertThat(sheet.mayPlace()).isFalse();
        assertThat(sheet.problems()).anyMatch(problem -> problem.contains("quantity cap"));
    }

    @Test
    void goodsUnderTheMinimumAreNotCharged() {
        CheckoutSheet.Result sheet = CheckoutSheet.price(List.of(lamp(1)), 0, 100_000L, true, 50_000L, 0, 0);
        assertThat(sheet.mayPlace()).isFalse();
        assertThat(sheet.problems()).anyMatch(problem -> problem.contains("minimum"));
    }

    @Test
    void aClosedShopIsNotCharged() {
        CheckoutSheet.Result sheet = CheckoutSheet.price(List.of(lamp(1)), 0, 100_000L, false, 0, 0, 0);
        assertThat(sheet.mayPlace()).isFalse();
        assertThat(sheet.problems()).anyMatch(problem -> problem.contains("closed"));
    }

    @Test
    void aShortWalletKeepsTheCart() {
        CheckoutSheet.Result sheet = CheckoutSheet.price(List.of(lamp(1)), 0, 1_000L, true, 0, 0, 0);
        assertThat(sheet.mayPlace()).isFalse();
        assertThat(sheet.shortfallRials()).isEqualTo(9_000L);
        assertThat(sheet.problems()).anyMatch(problem -> problem.contains("not enough"));
    }

    @Test
    void anUnreadWalletDoesNotPlace() {
        CheckoutSheet.Result sheet = CheckoutSheet.price(List.of(lamp(1)), 0, null, true, 0, 0, 0);
        assertThat(sheet.mayPlace()).isFalse();
        assertThat(sheet.problems()).anyMatch(problem -> problem.contains("could not be read"));
    }

    @Test
    void theBrowserAmountIsIgnored() {
        CheckoutSheet.Result sheet = CheckoutSheet.price(List.of(lamp(1)), 0, 10_000L, true, 0, 0, 1L);
        assertThat(sheet.chargedRials()).isEqualTo(10_000L);
        assertThat(sheet.notes()).anyMatch(note -> note.contains("ignored"));
        assertThat(sheet.mayPlace()).isTrue();
    }

    @Test
    void aBadTaxRateIsNotShownAsACharge() {
        CheckoutSheet.Result sheet = CheckoutSheet.price(List.of(lamp(1)), 10_001, 10_000L, true, 0, 0, 0);
        assertThat(sheet.mayPlace()).isFalse();
        assertThat(sheet.taxRials()).isZero();
    }

    @Test
    void notEnoughStockIsNamedOnTheLine() {
        CheckoutSheet.LineIn shortStock = new CheckoutSheet.LineIn(UUID.randomUUID(), "Lamp", 10_000L, 4, 1, true, true);
        CheckoutSheet.Result sheet = CheckoutSheet.price(List.of(shortStock), 0, 100_000L, true, 0, 0, 0);
        assertThat(sheet.lines().get(0).problems()).anyMatch(problem -> problem.contains("enough units"));
    }

    @Test
    void taxRoundsDown() {
        assertThat(CheckoutSheet.tax(10_001L, 1)).isEqualTo(1L);
    }

    private static CheckoutSheet.LineIn lamp(int quantity) {
        return new CheckoutSheet.LineIn(UUID.randomUUID(), "Lamp", 10_000L, quantity, 20, true, true);
    }
}
