package com.orderprocessing.webui.dto;

import java.util.List;

public record PublicShelfView(
        ShopWindowView window,
        List<String> categories,
        List<PublicProductView> products,
        boolean truncated
) {
}
