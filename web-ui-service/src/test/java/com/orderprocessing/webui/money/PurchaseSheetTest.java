package com.orderprocessing.webui.money;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PurchaseSheetTest {
    @Test
    void aQuotedLineChargesGoodsPlusTaxAndIgnoresTheBrowserAmount() {
        PurchaseSheet.Sheet sheet = PurchaseSheet.quote(
                List.of(line("Lamp", "100.00", 2, 5, true, true)),
                1000,
                50_000L,
                true,
                1L);
        assertThat(sheet.mayPlace()).isTrue();
        assertThat(sheet.goodsMinor()).isEqualTo(20_000L);
        assertThat(sheet.taxMinor()).isEqualTo(2_000L);
        assertThat(sheet.chargedMinor()).isEqualTo(22_000L);
        assertThat(sheet.shortfall()).isZero();
        assertThat(sheet.refusal()).isNull();
    }

    @Test
    void aClosedShopDoesNotCharge() {
        PurchaseSheet.Sheet sheet = PurchaseSheet.quote(List.of(line("Lamp", "100.00", 1, 5, true, true)),
                0, 50_000L, false, 9L);
        assertThat(sheet.mayPlace()).isFalse();
        assertThat(sheet.chargedMinor()).isZero();
        assertThat(sheet.refusal()).contains("closed");
    }

    @Test
    void aProductWithoutAPictureIsNotQuoted() {
        PurchaseSheet.Sheet sheet = PurchaseSheet.quote(List.of(line("Lamp", "100.00", 1, 5, true, false)),
                0, 50_000L, true, 0L);
        assertThat(sheet.refusal()).contains("no picture");
    }

    @Test
    void aShortBalanceNamesTheMissingRials() {
        PurchaseSheet.Sheet sheet = PurchaseSheet.quote(List.of(line("Lamp", "100.00", 1, 5, true, true)),
                0, 1_000L, true, 0L);
        assertThat(sheet.mayPlace()).isFalse();
        assertThat(sheet.shortfall()).isEqualTo(9_000L);
        assertThat(PurchaseSheet.lines(sheet)).anyMatch(row -> row.contains("Short: 9000 rials"));
    }

    @Test
    void aCartUnderTheShopMinimumIsNotCharged() {
        PurchaseSheet.Sheet sheet = PurchaseSheet.quote(List.of(line("Lamp", "10.00", 1, 5, true, true)),
                0, 50_000L, true, 1L, 20_000L, 0);
        assertThat(sheet.mayPlace()).isFalse();
        assertThat(sheet.chargedMinor()).isZero();
        assertThat(sheet.refusal()).contains("minimum");
    }

    @Test
    void aLineOverTheShopCapIsNotCharged() {
        PurchaseSheet.Sheet sheet = PurchaseSheet.quote(List.of(line("Lamp", "10.00", 6, 10, true, true)),
                0, 50_000L, true, 0L, 0L, 5);
        assertThat(sheet.refusal()).contains("line cap");
    }

    @Test
    void moreUnitsThanAvailableAreRefused() {
        PurchaseSheet.Sheet sheet = PurchaseSheet.quote(List.of(line("Lamp", "10.00", 4, 1, true, true)),
                0, 50_000L, true, 0L);
        assertThat(sheet.refusal()).contains("does not have");
    }

    private static PurchaseSheet.Line line(String name, String price, int quantity, int available,
                                           boolean active, boolean pictured) {
        return new PurchaseSheet.Line(name, new BigDecimal(price), quantity, available, active, pictured);
    }
}
