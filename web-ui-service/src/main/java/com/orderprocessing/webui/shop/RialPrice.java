package com.orderprocessing.webui.shop;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public final class RialPrice {
    private RialPrice() {
    }

    public static String format(long rials) {
        return format(java.math.BigDecimal.valueOf(rials));
    }

    public static String format(BigDecimal price) {
        if (price == null) {
            return "0 rials";
        }
        DecimalFormat format = new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(Locale.US));
        return format.format(price) + " rials";
    }
}
