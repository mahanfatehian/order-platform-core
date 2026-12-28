package com.orderprocessing.storeservice.dto;

import java.util.UUID;

public record ShelfPlaceRequest(UUID productId, String code) {
}
