package com.orderprocessing.webui.shop;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Puts accepted lines into a cart map. Skipped lines are not added. Nothing is charged.
 */
public final class RepeatCart {
    private RepeatCart() {
    }

    public static Map<UUID, Integer> quantities(List<BuyAgain.Pick> picks) {
        Map<UUID, Integer> quantities = new LinkedHashMap<>();
        if (picks == null) {
            return quantities;
        }
        for (BuyAgain.Pick pick : picks) {
            if (pick.added()) {
                quantities.put(pick.productId(), pick.quantity());
            }
        }
        return quantities;
    }

    public static String firstSkip(List<BuyAgain.Pick> picks) {
        if (picks == null) {
            return null;
        }
        for (BuyAgain.Pick pick : picks) {
            if (!pick.added() && pick.skipped() != null) {
                return pick.skipped();
            }
        }
        return null;
    }
}
