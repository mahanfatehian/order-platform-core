package com.orderprocessing.storeservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ShopWindowRequest(
        @NotBlank @Size(max = 80) String displayName,
        @Size(max = 400) String notice,
        @Size(max = 120) String supportEmail
) {
}
