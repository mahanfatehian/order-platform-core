package com.orderprocessing.storeservice.shop;

import java.util.UUID;

/**
 * A public shelf shows a product only after it has a picture. The read does not upload one.
 */
public final class PictureGate {
    private PictureGate() {
    }

    public static boolean onShelf(boolean active, UUID pictureId) {
        return active && pictureId != null;
    }
}
