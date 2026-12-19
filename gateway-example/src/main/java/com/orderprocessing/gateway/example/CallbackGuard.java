package com.orderprocessing.gateway.example;

/**
 * A browser return is untrusted. A card-shaped field is refused. The reported amount is never the amount posted.
 */
public final class CallbackGuard {
    private CallbackGuard() {
    }

    public static boolean looksLikeACardField(String value) {
        if (value == null) {
            return false;
        }
        String folded = value.toLowerCase();
        return folded.contains("card") || folded.contains("pan") || folded.contains("cvv") || folded.contains("cvc");
    }

    public static long amountToPost(long frozenRials, Long reportedRials) {
        return frozenRials;
    }
}
