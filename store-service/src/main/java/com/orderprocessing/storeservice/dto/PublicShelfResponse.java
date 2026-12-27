package com.orderprocessing.storeservice.dto;

import java.util.List;

public record PublicShelfResponse(
        ShopWindowResponse window,
        List<String> categories,
        List<PublicProductResponse> products,
        boolean truncated
) {
}
