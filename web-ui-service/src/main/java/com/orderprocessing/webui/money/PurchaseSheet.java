package com.orderprocessing.webui.money;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.orderprocessing.webui.shop.OrderFloor;
import com.orderprocessing.webui.shop.UnitCap;

/**
 * The sheet a customer reads before checkout. It does not place an order and it does not charge a wallet.
 * A browser total is ignored. The charged rials come from the quoted goods and the tax rate.
 */
public final class PurchaseSheet {
    private PurchaseSheet() {
    }

    public record Line(String name, BigDecimal unitPrice, int quantity, int available, boolean active, boolean pictured) {
    }

    public record Sheet(long goodsMinor, int rateBps, long taxMinor, long chargedMinor, long shortfall, String refusal) {
        public boolean mayPlace() {
            return refusal == null;
        }
    }

    public static Sheet quote(List<Line> lines, int rateBps, Long available, boolean shopOpen, long browserRials) {
        return quote(lines, rateBps, available, shopOpen, browserRials, 0, 0);
    }

    public static Sheet quote(List<Line> lines, int rateBps, Long available, boolean shopOpen, long browserRials,
                              long minOrderRials, int maxUnits) {
        if (!shopOpen) {
            return refused(rateBps, "The shop is closed today. Nothing was charged.");
        }
        if (lines == null || lines.isEmpty()) {
            return refused(rateBps, "The cart is empty.");
        }
        BigDecimal goods = BigDecimal.ZERO.setScale(WalletQuote.QUOTE_SCALE);
        for (Line line : lines) {
            String problem = lineProblem(line);
            if (problem != null) {
                return refused(rateBps, problem);
            }
            if (UnitCap.over(line.quantity(), maxUnits)) {
                return refused(rateBps, line.name() + " is over the shop line cap. Nothing was charged.");
            }
            goods = goods.add(line.unitPrice().multiply(BigDecimal.valueOf(line.quantity())));
        }
        CheckoutCharge charge = CheckoutCharge.quote(goods, rateBps);
        if (OrderFloor.below(charge.goodsMinor(), minOrderRials)) {
            return refused(rateBps, "This order is below the shop minimum. Nothing was charged.");
        }
        String money = charge.refusal(available);
        long shortfall = CheckoutShortfall.rials(charge.chargedMinor(), available);
        return new Sheet(charge.goodsMinor(), charge.rateBps(), charge.taxMinor(), charge.chargedMinor(),
                shortfall, money);
    }

    public static List<String> lines(Sheet sheet) {
        List<String> rows = new ArrayList<>();
        if (sheet == null) {
            return List.of("No quote was made.");
        }
        rows.add("Goods: " + sheet.goodsMinor() + " rials");
        rows.add("Tax: " + sheet.taxMinor() + " rials");
        rows.add("Charged: " + sheet.chargedMinor() + " rials");
        if (sheet.shortfall() > 0) {
            rows.add("Short: " + sheet.shortfall() + " rials");
        }
        if (sheet.refusal() != null) {
            rows.add(sheet.refusal());
        }
        return List.copyOf(rows);
    }

    private static String lineProblem(Line line) {
        if (line == null || line.name() == null || line.name().isBlank()) {
            return "A line needs a product name.";
        }
        if (!line.active()) {
            return line.name() + " is not for sale.";
        }
        if (!line.pictured()) {
            return line.name() + " has no picture, so it is not on the shelf.";
        }
        if (line.quantity() < 1) {
            return line.name() + " needs a quantity of at least 1.";
        }
        if (line.available() < line.quantity()) {
            return line.name() + " does not have that many units available.";
        }
        if (line.unitPrice() == null || line.unitPrice().signum() <= 0) {
            return line.name() + " has no price.";
        }
        return null;
    }

    private static Sheet refused(int rateBps, String reason) {
        int shown = rateBps < 0 || rateBps > CheckoutCharge.MAX_BPS ? 0 : rateBps;
        return new Sheet(0, shown, 0, 0, 0, reason);
    }
}
