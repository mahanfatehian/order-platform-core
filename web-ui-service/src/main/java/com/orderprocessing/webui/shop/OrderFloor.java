package com.orderprocessing.webui.shop;

/**
 * The smallest goods amount this shop will accept. Zero means no minimum.
 * The store service writes the same rule. This reader does not import it.
 */
public final class OrderFloor {
    public static final long MAX = 1_000_000_000L;

    private OrderFloor() {
    }

    public static long clean(Long rials) {
        if (rials == null) {
            return 0L;
        }
        if (rials < 0 || rials > MAX) {
            throw new IllegalArgumentException("Minimum order must be between 0 and 1000000000 rials");
        }
        return rials;
    }

    public static boolean below(long goodsRials, long minimum) {
        long floor = clean(minimum);
        return floor > 0 && goodsRials < floor;
    }

    public static String sentence(long minimum) {
        long floor = clean(minimum);
        if (floor == 0) {
            return "No minimum order.";
        }
        return "Minimum order: " + floor + " rials. A smaller cart is not charged.";
    }
}
