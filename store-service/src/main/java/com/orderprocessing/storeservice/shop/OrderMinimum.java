package com.orderprocessing.storeservice.shop;

/**
 * The smallest goods amount a shop will accept. Zero means no minimum.
 * This check does not charge a wallet.
 */
public final class OrderMinimum {
    public static final long MAX = 1_000_000_000L;

    private OrderMinimum() {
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
}
