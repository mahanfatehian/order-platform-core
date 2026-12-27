package com.orderprocessing.storeservice.dto;

import java.time.LocalDate;

public record ShopClosureRequest(LocalDate date, String reason) {
    public ShopClosureRequest(String reason) {
        this(null, reason);
    }
}
