package com.orderprocessing.storeservice.shop;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * What the public shelf may say before a customer signs in. It does not place an order.
 */
public final class ShopPromise {
    private ShopPromise() {
    }

    public record Promise(boolean open, String nextOpenDay, int returnDays, int pictured, List<String> lines) {
        public boolean canSell() {
            return open && pictured > 0;
        }
    }

    public static Promise of(String openDays, int returnDays, int pictured, LocalDate today) {
        return of(openDays, returnDays, pictured, today, Set.of());
    }

    public static Promise of(String openDays, int returnDays, int pictured, LocalDate today,
                             Set<LocalDate> closures) {
        int days = ReturnDays.clean(returnDays);
        boolean open = SellToday.canTakeOrder(openDays, today, Math.max(pictured, 1), closures) && pictured > 0;
        String next = DayName.of(SellToday.nextDay(openDays, today));
        List<String> lines = new ArrayList<>();
        if (pictured < 1) {
            lines.add("No pictured product is on the shelf.");
        } else if (open) {
            lines.add("Open today.");
        } else if (next.isEmpty()) {
            lines.add("Closed. No open day is saved.");
        } else {
            lines.add("Closed today. Next open day: " + next + ".");
        }
        lines.add(ReturnPromise.text(days));
        lines.add("Sign in to buy. There is no guest checkout.");
        return new Promise(open, next, days, pictured, List.copyOf(lines));
    }
}
