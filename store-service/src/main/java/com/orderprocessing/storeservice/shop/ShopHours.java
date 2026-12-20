package com.orderprocessing.storeservice.shop;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * The days a shop accepts a new order. Saving this does not move money.
 * A blank saved value means every day. A merchant who clears every day is closed all week.
 */
public final class ShopHours {
    public static final ZoneId TEHRAN = ZoneId.of("Asia/Tehran");
    public static final String EVERY_DAY = "MON,TUE,WED,THU,FRI,SAT,SUN";

    private ShopHours() {
    }

    public static String clean(String raw) {
        if (raw == null) {
            return EVERY_DAY;
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            return "";
        }
        EnumSet<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
        for (String part : trimmed.split(",")) {
            String token = part.trim().toUpperCase();
            if (token.isEmpty()) {
                continue;
            }
            days.add(day(token));
        }
        return join(days);
    }

    public static boolean openOn(String stored, DayOfWeek day) {
        if (day == null) {
            return false;
        }
        String canonical = clean(stored);
        if (canonical.isEmpty()) {
            return false;
        }
        return canonical.contains(token(day));
    }

    public static boolean openToday(String stored, LocalDate today) {
        if (today == null) {
            return false;
        }
        return openOn(stored, today.getDayOfWeek());
    }

    public static DayOfWeek nextOpenDay(String stored, LocalDate today) {
        if (today == null || clean(stored).isEmpty()) {
            return null;
        }
        for (int offset = 1; offset <= 7; offset++) {
            DayOfWeek candidate = today.plusDays(offset).getDayOfWeek();
            if (openOn(stored, candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private static DayOfWeek day(String token) {
        return switch (token) {
            case "MON" -> DayOfWeek.MONDAY;
            case "TUE" -> DayOfWeek.TUESDAY;
            case "WED" -> DayOfWeek.WEDNESDAY;
            case "THU" -> DayOfWeek.THURSDAY;
            case "FRI" -> DayOfWeek.FRIDAY;
            case "SAT" -> DayOfWeek.SATURDAY;
            case "SUN" -> DayOfWeek.SUNDAY;
            default -> throw new IllegalArgumentException("A shop day must be MON, TUE, WED, THU, FRI, SAT, or SUN");
        };
    }

    private static String token(DayOfWeek day) {
        return switch (day) {
            case MONDAY -> "MON";
            case TUESDAY -> "TUE";
            case WEDNESDAY -> "WED";
            case THURSDAY -> "THU";
            case FRIDAY -> "FRI";
            case SATURDAY -> "SAT";
            case SUNDAY -> "SUN";
        };
    }

    private static String join(EnumSet<DayOfWeek> days) {
        List<String> tokens = new ArrayList<>();
        for (DayOfWeek day : DayOfWeek.values()) {
            if (days.contains(day)) {
                tokens.add(token(day));
            }
        }
        return String.join(",", tokens);
    }
}
