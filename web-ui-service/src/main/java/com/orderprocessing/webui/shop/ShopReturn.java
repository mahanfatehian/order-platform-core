package com.orderprocessing.webui.shop;

/**
 * A return path after sign-in. Only a local shop path is accepted. An open redirect is refused.
 */
public final class ShopReturn {
    private ShopReturn() {
    }

    public static String buyHref(String productPath) {
        String next = allow(productPath);
        return next == null ? "/login" : "/login?next=" + next;
    }

    public static String allow(String candidate) {
        if (candidate == null) {
            return null;
        }
        String path = candidate.trim();
        if (!path.startsWith("/shop")) {
            return null;
        }
        if (path.startsWith("//") || path.contains("\\") || path.contains("://") || path.contains("@")) {
            return null;
        }
        if (path.contains("\n") || path.contains("\r")) {
            return null;
        }
        return path;
    }
}
