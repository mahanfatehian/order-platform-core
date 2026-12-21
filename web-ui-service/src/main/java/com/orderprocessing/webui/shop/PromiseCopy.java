package com.orderprocessing.webui.shop;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Public sentences for the saved shop window. The store service writes the same rules.
 * This reader does not import that module.
 */
public final class PromiseCopy {
    private PromiseCopy() {
    }

    public static List<String> lines(String openDays, int returnDays, boolean hasPicture, LocalDate today) {
        List<String> lines = new ArrayList<>();
        if (!hasPicture) {
            lines.add("No pictured product is on the shelf.");
        } else if (ShopDay.openOn(openDays, today == null ? null : today.getDayOfWeek())) {
            lines.add("Open today.");
        } else {
            String next = nextName(openDays, today);
            lines.add(next.isEmpty() ? "Closed. No open day is saved." : "Closed today. Next open day: " + next + ".");
        }
        if (returnDays <= 0) {
            lines.add("This shop does not take a return.");
        } else if (returnDays == 1) {
            lines.add("A return may be requested for 1 day after delivery.");
        } else {
            lines.add("A return may be requested for " + returnDays + " days after delivery.");
        }
        lines.add("Sign in to buy. There is no guest checkout.");
        return List.copyOf(lines);
    }

    private static String nextName(String openDays, LocalDate today) {
        if (today == null) {
            return "";
        }
        for (int offset = 1; offset <= 7; offset++) {
            DayOfWeek day = today.plusDays(offset).getDayOfWeek();
            if (ShopDay.openOn(openDays, day)) {
                String lower = day.name().toLowerCase();
                return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
            }
        }
        return "";
    }
}
