package com.orderprocessing.storeservice.dto;

import java.util.UUID;

public record ReorderPointRequest(UUID productId, String units) {
}
