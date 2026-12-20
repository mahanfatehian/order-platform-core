package com.orderprocessing.storeservice.dto;

public record ShopWindowResponse(String displayName, String notice, String supportEmail,
                                 String openDays, int returnDays) {
    public ShopWindowResponse(String displayName, String notice, String supportEmail) {
        this(displayName, notice, supportEmail, "MON,TUE,WED,THU,FRI,SAT,SUN", 30);
    }
}
