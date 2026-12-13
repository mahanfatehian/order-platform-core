package com.orderprocessing.webui.shop;

import java.util.List;

/**
 * The path a merchant follows to sell on this shop. It is not a launch.
 */
public final class MerchantSale {
    private MerchantSale() {
    }

    public static List<String> steps() {
        return List.of(
                "Create a product and store a picture.",
                "Receive stock. A product without stock cannot be bought.",
                "Keep payment.gateway on iran-sandbox, or set iran-company and payment.iran.merchant-id.",
                "The customer pays at checkout through the gateway.",
                "The wallet is charged only after that verify succeeds, and the order is placed only then.",
                "Warehouse packs and delivery ships. This is not a launch."
        );
    }
}
