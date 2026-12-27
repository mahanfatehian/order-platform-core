package com.orderprocessing.storeservice.dto;

import java.time.LocalDate;
import java.util.List;

public record ShopWindowResponse(String displayName, String notice, String supportEmail,
                                 String openDays, int returnDays, long minOrderRials, int maxUnits,
                                 List<LocalDate> closures) {
    public ShopWindowResponse {
        closures = closures == null ? List.of() : List.copyOf(closures);
    }

    public ShopWindowResponse(String displayName, String notice, String supportEmail) {
        this(displayName, notice, supportEmail, "MON,TUE,WED,THU,FRI,SAT,SUN", 30, 0, 0, List.of());
    }

    public ShopWindowResponse(String displayName, String notice, String supportEmail, String openDays, int returnDays) {
        this(displayName, notice, supportEmail, openDays, returnDays, 0, 0, List.of());
    }

    public ShopWindowResponse(String displayName, String notice, String supportEmail,
                              String openDays, int returnDays, long minOrderRials, int maxUnits) {
        this(displayName, notice, supportEmail, openDays, returnDays, minOrderRials, maxUnits, List.of());
    }
}
