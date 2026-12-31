package com.orderprocessing.webui.dto;

import java.util.UUID;

public record ShelfLabelView(UUID productId, String label, boolean shown) {
}
