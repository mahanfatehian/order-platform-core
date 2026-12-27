package com.orderprocessing.storeservice.dto;

import com.orderprocessing.storeservice.model.ShopClosure;

import java.time.LocalDate;

public record ShopClosureResponse(LocalDate date, String reason) {
    public static ShopClosureResponse from(ShopClosure closure) {
        return new ShopClosureResponse(closure.getClosedOn(), closure.getReason());
    }
}
