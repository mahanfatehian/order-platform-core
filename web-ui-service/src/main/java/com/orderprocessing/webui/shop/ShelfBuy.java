package com.orderprocessing.webui.shop;

import java.util.UUID;

/**
 * A product may enter the cart only when it is for sale and has a picture.
 * This check does not charge a wallet.
 */
public final class ShelfBuy {
    private ShelfBuy() {
    }

    public static String refusal(boolean active, UUID pictureId, int quantity, int available) {
        if (!active) {
            return "This product is not for sale.";
        }
        if (pictureId == null) {
            return "This product has no picture, so it cannot be bought.";
        }
        if (quantity < 1) {
            return "Quantity must be at least 1.";
        }
        if (available < quantity) {
            return "Not enough units are available.";
        }
        return null;
    }
}
