package com.orderprocessing.webui.shop;

import java.util.List;

/**
 * The sentence shown after buy-again. It does not charge.
 */
public final class BuyAgainNotice {
    private BuyAgainNotice() {
    }

    public static String of(List<BuyAgain.Pick> picks) {
        if (RepeatCart.quantities(picks).isEmpty()) {
            String skip = RepeatCart.firstSkip(picks);
            return skip == null ? "Nothing from this order can be bought again." : skip;
        }
        return "The lines that can still be bought were added. Nothing was charged.";
    }

    public static boolean added(List<BuyAgain.Pick> picks) {
        return !RepeatCart.quantities(picks).isEmpty();
    }
}
