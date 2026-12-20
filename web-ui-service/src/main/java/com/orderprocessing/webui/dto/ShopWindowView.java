package com.orderprocessing.webui.dto;

public record ShopWindowView(String displayName, String notice, String supportEmail, String openDays, int returnDays) {
    public ShopWindowView(String displayName, String notice, String supportEmail) {
        this(displayName, notice, supportEmail, "MON,TUE,WED,THU,FRI,SAT,SUN", 30);
    }
}
