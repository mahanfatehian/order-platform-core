package com.orderprocessing.webui.shop;

import java.util.UUID;

public final class ShopPictures {
    private ShopPictures() {
    }

    public static String src(UUID productId, UUID pictureId) {
        if (productId == null || pictureId == null) {
            return "";
        }
        return "/shop/products/" + productId + "/pictures/" + pictureId;
    }
}
