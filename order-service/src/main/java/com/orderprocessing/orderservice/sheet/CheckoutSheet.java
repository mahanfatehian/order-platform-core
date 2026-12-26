package com.orderprocessing.orderservice.sheet;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The numbers a shopper is shown before an order is placed.
 * Building a sheet does not hold, capture, or refund.
 * A browser-reported amount is ignored.
 */
public final class CheckoutSheet {
    public static final int MAX_RATE_BPS = 10_000;

    private CheckoutSheet() {
    }

    public record LineIn(
            UUID productId,
            String name,
            long unitRials,
            int quantity,
            int available,
            boolean active,
            boolean pictured
    ) {
    }

    public record LineOut(UUID productId, String name, int quantity, long lineRials, List<String> problems) {
    }

    public record Result(
            List<LineOut> lines,
            long goodsRials,
            int rateBps,
            long taxRials,
            long chargedRials,
            long shortfallRials,
            long minimumRials,
            boolean shopOpen,
            List<String> problems,
            List<String> notes,
            boolean mayPlace
    ) {
    }

    public static Result price(
            List<LineIn> lines,
            int rateBps,
            Long availableRials,
            boolean shopOpen,
            long minimumRials,
            int maxUnits,
            long browserRials
    ) {
        List<LineOut> priced = new ArrayList<>();
        List<String> problems = new ArrayList<>();
        List<String> notes = new ArrayList<>();
        long goods = 0L;
        if (lines == null || lines.isEmpty()) {
            problems.add("The cart is empty. Nothing was charged.");
        } else {
            for (LineIn line : lines) {
                List<String> lineProblems = lineProblems(line, maxUnits);
                long lineRials = lineProblems.isEmpty() ? line.unitRials() * line.quantity() : 0L;
                goods += lineRials;
                priced.add(new LineOut(line.productId(), shownName(line.name()), line.quantity(), lineRials, List.copyOf(lineProblems)));
                problems.addAll(lineProblems);
            }
        }
        if (rateBps < 0 || rateBps > MAX_RATE_BPS) {
            problems.add("The tax rate is not a rate this shop can show.");
            rateBps = 0;
        }
        long tax = tax(goods, rateBps);
        long charged = goods + tax;
        if (minimumRials > 0 && goods < minimumRials) {
            problems.add("This order is below the shop minimum. Nothing was charged.");
        }
        if (!shopOpen) {
            problems.add("The shop is closed today. Nothing was charged.");
        }
        long shortfall = 0L;
        if (availableRials == null) {
            problems.add("The wallet could not be read. Nothing was charged.");
        } else if (charged > availableRials) {
            shortfall = charged - availableRials;
            problems.add("Wallet balance is not enough for this order. Your cart was kept.");
        }
        if (browserRials != charged) {
            notes.add("The amount typed in the browser was ignored. The sheet uses the shelf prices.");
        }
        notes.add("Prices are rials. Sign in is required. There is no guest checkout.");
        boolean mayPlace = problems.isEmpty() && charged > 0;
        return new Result(List.copyOf(priced), goods, rateBps, tax, charged, shortfall, minimumRials,
                shopOpen, List.copyOf(problems), List.copyOf(notes), mayPlace);
    }

    public static String text(Result sheet) {
        StringBuilder body = new StringBuilder();
        body.append("Checkout sheet\n");
        if (sheet.lines().isEmpty()) {
            body.append("No lines.\n");
        }
        for (LineOut line : sheet.lines()) {
            body.append(line.name()).append(" × ").append(line.quantity()).append(" — ").append(format(line.lineRials())).append('\n');
            for (String problem : line.problems()) {
                body.append("  ").append(problem).append('\n');
            }
        }
        body.append("Goods ").append(format(sheet.goodsRials())).append('\n');
        body.append("Tax ").append(sheet.rateBps()).append(" bps ").append(format(sheet.taxRials())).append('\n');
        body.append("Charged ").append(format(sheet.chargedRials())).append('\n');
        if (sheet.shortfallRials() > 0) {
            body.append("Short ").append(format(sheet.shortfallRials())).append('\n');
        }
        for (String problem : sheet.problems()) {
            body.append(problem).append('\n');
        }
        for (String note : sheet.notes()) {
            body.append(note).append('\n');
        }
        body.append(sheet.mayPlace() ? "This sheet can be placed. Nothing has been charged yet." : "This sheet cannot be placed. Nothing was charged.");
        return body.toString();
    }

    private static List<String> lineProblems(LineIn line, int maxUnits) {
        List<String> problems = new ArrayList<>();
        String name = shownName(line.name());
        if (!line.active()) {
            problems.add(name + " is not for sale.");
        }
        if (!line.pictured()) {
            problems.add(name + " has no picture, so it cannot be bought.");
        }
        if (line.quantity() < 1) {
            problems.add(name + " needs a quantity of at least 1.");
        }
        if (line.unitRials() < 0) {
            problems.add(name + " does not have a rial price.");
        }
        if (line.available() < line.quantity()) {
            problems.add(name + " does not have enough units available.");
        }
        if (maxUnits > 0 && line.quantity() > maxUnits) {
            problems.add(name + " is over the shop quantity cap.");
        }
        return problems;
    }

    private static String shownName(String name) {
        if (name == null || name.isBlank()) {
            return "A product";
        }
        return name.trim();
    }

    static long tax(long goods, int rateBps) {
        if (goods <= 0 || rateBps <= 0) {
            return 0L;
        }
        return BigDecimal.valueOf(goods)
                .multiply(BigDecimal.valueOf(rateBps))
                .divide(BigDecimal.valueOf(MAX_RATE_BPS), 0, RoundingMode.DOWN)
                .longValueExact();
    }

    public static String format(long rials) {
        return String.format("%,d rials", rials);
    }
}
