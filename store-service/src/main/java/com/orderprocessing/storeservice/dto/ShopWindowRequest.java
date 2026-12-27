package com.orderprocessing.storeservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ShopWindowRequest(
        @NotBlank @Size(max = 80) String displayName,
        @Size(max = 400) String notice,
        @Size(max = 120) String supportEmail,
        @Size(max = 40) String openDays,
        Integer returnDays,
        Long minOrderRials,
        Integer maxUnits
) {
    public ShopWindowRequest(String displayName, String notice, String supportEmail) {
        this(displayName, notice, supportEmail, null, null, null, null);
    }

    public ShopWindowRequest(String displayName, String notice, String supportEmail, String openDays, Integer returnDays) {
        this(displayName, notice, supportEmail, openDays, returnDays, null, null);
    }
}
