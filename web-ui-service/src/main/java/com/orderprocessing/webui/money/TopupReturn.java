package com.orderprocessing.webui.money;

import java.util.UUID;

/**
 * A gateway return may ask the wallet to verify only when this shop froze that intent.
 * The browser status is not enough.
 */
public final class TopupReturn {
    private TopupReturn() {
    }

    public record Pending(UUID intentId, long amountRials, String next, boolean placeOrder) {
    }

    public static boolean canComplete(Pending pending, UUID intentId, String authority) {
        return pending != null
                && intentId != null
                && authority != null
                && !authority.isBlank()
                && intentId.equals(pending.intentId())
                && pending.amountRials() > 0;
    }

    public static String safeNext(String next) {
        if (next == null || !next.startsWith("/app/") || next.contains("://") || next.startsWith("//")) {
            return "/app";
        }
        return next;
    }
}
