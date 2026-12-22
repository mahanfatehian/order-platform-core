package com.orderprocessing.webui.dto;

public record ShopWindowView(String displayName, String notice, String supportEmail, String openDays, int returnDays,
                             long minOrderRials, int maxUnits) {
    public ShopWindowView(String displayName, String notice, String supportEmail) {
        this(displayName, notice, supportEmail, "MON,TUE,WED,THU,FRI,SAT,SUN", 30, 0, 0);
    }

    public ShopWindowView(String displayName, String notice, String supportEmail, String openDays, int returnDays) {
        this(displayName, notice, supportEmail, openDays, returnDays, 0, 0);
    }
}
